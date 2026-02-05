package com.mall.search.sevice.Impl;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.json.JsonData;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.mall.api.common.vo.PropertyItemVo;
import com.mall.api.common.vo.SalePropertyVo;
import com.mall.api.search.model.SeckillGood;
import com.mall.api.search.model.SkuEs;
import com.mall.api.search.vo.ShopSearchVo;
import com.mall.search.mapper.SeckillGoodMapper;
import com.mall.search.sevice.SeckillGoodService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregation;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeckillGoodServiceImpl implements SeckillGoodService {

    @Resource
    private SeckillGoodMapper seckillGoodMapper;

    private final ElasticsearchOperations operations;

    @Override
    public void add(SeckillGood seckillGood) {
        String attrMap = seckillGood.getSkuAttribute();

        if(!attrMap.isEmpty()){
            seckillGood.setAttrMap(JSON.parseObject(attrMap, new TypeReference<>() {
            }));
        }
        seckillGoodMapper.save(seckillGood);
    }

    @Override
    public void del(String id) {
        seckillGoodMapper.deleteById(id);
    }

    @Override
    public ShopSearchVo<SeckillGood> search(Map<String, Object> searchMap) {
        // 1. 拼装查询条件
        NativeQuery query = queryBuilder(searchMap).build();

        // 2. 发请求到 ES
        SearchHits<SeckillGood> hits = operations.search(query, SeckillGood.class);

        // 3. 构造返回对象
        ShopSearchVo<SeckillGood> result = new ShopSearchVo<>();
        result.setTotal(hits.getTotalHits());

        /* 3.1 商品列表 + 高亮 */
        List<SeckillGood> skuList = new ArrayList<>();
        for (SearchHit<SeckillGood> hit : hits.getSearchHits()) {
            SeckillGood sku = hit.getContent();
            List<String> hl = hit.getHighlightField("name");
            if (!hl.isEmpty()) {
                sku.setName(hl.get(0));
            }
            skuList.add(sku);
        }
        result.setData(skuList);

        /* 3.2 聚合结果 */
        Map<String, List<String>> groupMap =
                parseGroup((ElasticsearchAggregations) hits.getAggregations());
        result.setCategoryList(groupMap.getOrDefault("categoryList", List.of()));
        result.setBrandList(groupMap.getOrDefault("brandList", List.of()));

        /* 3.3 销售属性面板 */
        attrParse(result);   // 小幅改造，见下

        return result;
    }

    /**
     * 根据前端传参拼出 ES 查询 DSL：
     * 1. 有关键词 → 做全文匹配
     * 2. 选了分类/品牌 → 做过滤
     * 3. 没选分类/品牌 → 顺带把对应字段聚出来，供前端生成筛选项
     */
    public NativeQueryBuilder queryBuilder(Map<String, Object> param) {
        NativeQueryBuilder builder = NativeQuery.builder();
        BoolQuery.Builder bool = QueryBuilders.bool();

        /* ---------- 短路：仅按 id 查询 ---------- */
        if (param != null && StringUtils.hasText((String) param.get("skuId"))) {
            builder.withQuery(
                    QueryBuilders.term()
                            .field("id")          // ES 中的字段名
                            .value(param.get("skuId").toString())
                            .build()._toQuery()
            );
            // 不聚合、不分页、不排序、不做任何其它过滤
            return builder;
        }

        // 1. 关键词搜索（匹配商品名称）
        if (param != null && StringUtils.hasText((String) param.get("keyword"))) {
            bool.must(QueryBuilders.match()
                    .field("name")
                    .query(param.get("keyword").toString())
                    .build()._toQuery());

            /* ---------- 7. 高亮：与关键词搜索合并到同一个 builder ---------- */
            List<HighlightField> hf = List.of(
                    new HighlightField("name")
            );
            HighlightParameters hp = HighlightParameters.builder()
                    .withPreTags("<em style=\"color: #e4393c;\">")
                    .withPostTags("</em>")
                    .withNumberOfFragments(1)
                    .withFragmentSize(200)
                    .withRequireFieldMatch(false) // 允许非查询字段高亮（可选）
                    .build();

            builder.withHighlightQuery(new HighlightQuery(new Highlight(hp, hf), SkuEs.class));

        }

        if (param != null && StringUtils.hasText((String) param.get("activityId"))) {
            bool.filter(QueryBuilders.term()
                    .field("activityId")
                    .value(param.get("activityId").toString())
                    .build()._toQuery());
        }
        // 1. spu过滤（用户点了某个品牌）-- term精确查询
        if (param != null && StringUtils.hasText((String) param.get("spuId"))) {
            bool.filter(QueryBuilders.term()
                    .field("spuId")
                    .value(param.get("spuId").toString())
                    .build()._toQuery());
        }

        // 2. 品牌过滤（用户点了某个品牌）-- term精确查询
        if (param != null && StringUtils.hasText((String) param.get("brandId"))) {
            bool.filter(QueryBuilders.term()
                    .field("brandId")
                    .value(param.get("brandId").toString())
                    .build()._toQuery());
        }

        // 3. 分类过滤（用户点了某个分类）
        if (param != null && StringUtils.hasText((String) param.get("categoryId"))) {
            bool.filter(QueryBuilders.term()
                    .field("categoryId")
                    .value(param.get("categoryId").toString())
                    .build()._toQuery());
        }

        // 4. 动态属性过滤 -- match模糊查询不区分字符大小写 attr_属性名
        if (param != null) {
            param.entrySet()
                    .stream()
                    .filter(e -> e.getKey() != null && e.getKey().startsWith("attr_"))
                    .forEach(e -> {
                        // 属性名：去掉前缀
                        String attrValue = e.getValue().toString();
                        if (StringUtils.hasText(attrValue)) {
                            bool.filter(QueryBuilders.match()
                                    .field("skuAttribute")
                                    .query(attrValue)   // 整个 json 里包含该值即可
                                    .build()
                                    ._toQuery());
                        }
                    });
        }

        // 5. 价格区间过滤
        if (param != null && StringUtils.hasText((String) param.get("priceRange"))) {
            String rangeStr = (String) param.get("priceRange");
            int idx = rangeStr.indexOf('_');
            if (idx >= 0) {
                RangeQuery.Builder range = QueryBuilders.range().field("price");
                String low  = rangeStr.substring(0, idx);
                String high = rangeStr.substring(idx + 1);

                if (!low.isEmpty())  range.gte(JsonData.of(low));
                if (!high.isEmpty()) range.lte(JsonData.of(high));

                bool.filter(range.build()._toQuery());
            }
        }

        /* ---------- 在 queryBuilder 方法里追加 ---------- */
        // 6. 排序
        String sortField = param == null ? null : (String) param.get("sortField");
        String sortOrder  = param == null ? null : (String) param.get("sortOrder");

        if (StringUtils.hasText(sortField)) {
            // 只允许指定字段，防止恶意排序
            Set<String> allowFields = Set.of("price", "updateTime");
            if (!allowFields.contains(sortField)) {
                throw new IllegalArgumentException("非法排序字段: " + sortField);
            }
            SortOrder esSort = "desc".equalsIgnoreCase(sortOrder)
                    ? SortOrder.Desc
                    : SortOrder.Asc;

            builder.withSort(SortOptions.of(so -> so
                    .field(f -> f.field(sortField).order(esSort))));
        }

        builder.withQuery(bool.build()._toQuery());

        /* ---------- 新增分页查询 ---------- */
        int pageNo   = param == null || param.get("pageNo") == null ? 1 : Integer.parseInt(param.get("pageNo").toString());
        int pageSize = param == null || param.get("pageSize") == null ? 20 : Integer.parseInt(param.get("pageSize").toString());
        builder.withPageable(PageRequest.of(pageNo - 1, pageSize));

        // 4. 决定要不要聚分类/品牌：只有当用户没选时才聚合，避免已选项再出现
        group(builder, param);

        return builder;
    }

    /* -------------------- 聚合构造 -------------------- */
    /**
     * 把“左侧筛选项”拼进查询：
     * - 用户没选分类 → 聚出分类列表
     * - 用户没选品牌 → 聚出品牌列表
     */
    private void group(NativeQueryBuilder builder, Map<String, Object> param) {
        if (param == null || !StringUtils.hasText((String) param.get("categoryId"))) {
            builder.withAggregation("categoryList",
                    Aggregation.of(a -> a.terms(t -> t.field("categoryName.keyword").size(100))));
        }
        if (param == null || !StringUtils.hasText((String) param.get("brandId"))) {
            builder.withAggregation("brandList",
                    Aggregation.of(a -> a.terms(t -> t.field("brandName.keyword").size(100))));
        }

    }

    /* -------------------- 聚合解析 -------------------- */
    /**
     * 把 ES 返回的聚合结果转成前端需要的简单 Map：
     * key   = 聚合名称（categoryId / brandId）
     * value = 桶的 key 列表（["手机","电脑"] / ["华为","小米"]）
     */
    private Map<String, List<String>> parseGroup(ElasticsearchAggregations aggs) {
        if (aggs == null) return Map.of();

        Map<String, List<String>> map = new HashMap<>();

        for (Map.Entry<String, ElasticsearchAggregation> entry : aggs.aggregationsAsMap().entrySet()) {
            String name = entry.getKey();                 // 聚合名
            ElasticsearchAggregation esAgg = entry.getValue();
            Aggregate agg = esAgg.aggregation().getAggregate();

            // 只处理字符串类型 terms 聚合
            if (agg._get() instanceof StringTermsAggregate terms) {
                List<String> buckets = terms.buckets().array()
                        .stream()
                        .map(b -> b.key().stringValue()) // 桶的 key
                        .collect(Collectors.toList());
                map.put(name, buckets);
            }
        }
        return map;
    }

    /**
     * 把 data 列表里每条 SKU 的 skuAttribute 字符串汇总为
     * saleProperties 结构（id 随机，name 即属性名，properties 即值列表）
     */
    private void attrParse(ShopSearchVo<SeckillGood> result) {
        List<SeckillGood> data = result.getData();
        if (data == null || data.isEmpty()) return;

        // 1. 按属性名分组
        Map<String, Set<String>> temp = new LinkedHashMap<>();
        for (SeckillGood sku : data) {
            String json = sku.getSkuAttribute();
            if (!StringUtils.hasText(json)) continue;
            Map<String, String> map = JSON.parseObject(json, new TypeReference<>() {});
            map.forEach((k, v) -> temp.computeIfAbsent(k, x -> new LinkedHashSet<>()).add(v));
        }

        // 2. 组装成目标结构
        List<SalePropertyVo> saleProperties = new ArrayList<>();
        temp.forEach((name, values) -> {
            SalePropertyVo spvo = new SalePropertyVo();
            spvo.setId(UUID.randomUUID().toString());   // 随机 ID
            spvo.setName(name);
            spvo.setProperties(values.stream()
                    .map(v -> {
                        PropertyItemVo pvo = new PropertyItemVo();
                        pvo.setId(UUID.randomUUID().toString()); // 随机 ID
                        pvo.setName(v);
                        return pvo;
                    })
                    .collect(Collectors.toList()));
            saleProperties.add(spvo);
        });

        // 3. 放入结果（覆盖旧 attrMaps）
        result.setSaleProperties(saleProperties);
    }

}
