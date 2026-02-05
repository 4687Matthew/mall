package com.mall.service.druid.controller;

import com.mall.api.druid.model.HotGoods;
import com.mall.api.druid.util.DruidPage;
import com.mall.common.Result;
import com.mall.service.druid.service.impl.HotGoodsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "HotGoodsController")
@RequiredArgsConstructor
@RestController
@RequestMapping("hotgood")
public class HotGoodsController {

    private final HotGoodsServiceImpl hotGoodsService;

    /**
     * 按“过去时间段”倒序查询热榜商品 TopN
     *
     * <p>示例：
     * <pre>
     * GET /hot-goods/search?size=10&num=2&unit=day   → 查询“2天内”最新的 10 条记录
     * GET /hot-goods/search?size=20&num=3&unit=hour  → 查询“3小时内”最新的 20 条记录
     * </pre>
     *
     * @param size 需要返回的条数（≥1）
     * @param num  时间回退量（≥1）
     * @param unit 时间单位，仅支持 "hour" / "day"（忽略大小写）
     * @return 按时间倒序排列的热榜商品列表，可能为空但不会为 null
     */
    @GetMapping("search")
    @Operation(
            summary = "查询过去时间的前n条记录",
            parameters = {
                    @Parameter(name = "size", description = "返回条数", required = true, example = "10"),
                    @Parameter(name = "num",  description = "时间回退量", required = true, example = "2"),
                    @Parameter(name = "unit", description = "时间单位 hour/day", required = true, example = "day")
            }
    )
    public Result<List<HotGoods>> search(@RequestParam("size") Integer size,
                                         @RequestParam("num")  Integer num,
                                         @RequestParam("unit") String unit) {
        return Result.success(hotGoodsService.search(size, num, unit));
    }

    /**
     * 按“过去时间段”倒序查询热榜商品 TopN，并可排除指定 URI 的商品。
     *
     * <p>使用场景：前端已展示部分商品，下拉加载更多时需排除已出现过的 URI，防止重复。
     *
     * <p>示例：
     * <pre>
     * POST /hot-goods/searchExclude?size=10&num=2&unit=day
     * Body: ["item-1001","item-1002"]
     * → 查询“2天内”最新的 10 条记录，并排除 URI 为 item-1001、item-1002 的商品
     * </pre>
     *
     * @param size 需要返回的条数（≥1）
     * @param num  时间回退量（≥1）
     * @param unit 时间单位，仅支持 "hour" / "day"（忽略大小写）
     * @param uris 需要排除的商品 URI 列表，可为空或 null
     * @return 按时间倒序排列、已排除指定 URI 的热榜商品列表，可能为空但不会为 null
     */
    @PostMapping("searchExclude")
    @Operation(
            summary = "查询过去时间的前n条记录（支持排除指定URI）",
            parameters = {
                    @Parameter(name = "size", description = "返回条数", required = true, example = "10"),
                    @Parameter(name = "num",  description = "时间回退量", required = true, example = "2"),
                    @Parameter(name = "unit", description = "时间单位 hour/day", required = true, example = "day")
            }
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "需要排除的商品 URI 列表（JSON 数组），可为空",
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = "[\"/1981620816412020755.html\"]")
            )
    )
    public Result<List<HotGoods>> searchExclude(@RequestParam("size") Integer size,
                                                @RequestParam("num")  Integer num,
                                                @RequestParam("unit") String unit,
                                                @RequestBody List<String> uris) {
        return Result.success(hotGoodsService.searchExclude(size, num, unit, uris));
    }

    /**
     * 按“过去时间段”倒序查询热榜商品 TopN，并可排除指定 URI 的商品。
     *
     * <p>使用场景：前端已展示部分商品，下拉加载更多时需排除已出现过的 URI，防止重复。
     *
     * <p>示例：
     * <pre>
     * POST /hot-goods/searchExclude?size=10&num=2&unit=day
     * Body: ["item-1001","item-1002"]
     * → 查询“2天内”最新的 10 条记录，并排除 URI 为 item-1001、item-1002 的商品
     * </pre>
     *
     * @param size 需要返回的条数（≥1）
     * @param num  时间回退量（≥1）
     * @param unit 时间单位，仅支持 "hour" / "day"（忽略大小写）
     * @param uris 需要排除的商品 URI 列表，可为空或 null
     * @return 按时间倒序排列、已排除指定 URI 的热榜商品列表，可能为空但不会为 null
     */
    @PostMapping("searchHotGoods")
    @Operation(
            summary = "查询热门商品",
            parameters = {
                    @Parameter(name = "size", description = "返回条数", required = true, example = "10"),
                    @Parameter(name = "num",  description = "时间回退量", required = true, example = "2"),
                    @Parameter(name = "unit", description = "时间单位 hour/day", required = true, example = "day"),
                    @Parameter(name = "max", description = "count数超过多少视为热门", required = true, example = "1000")
            }
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "需要排除的商品 URI 列表（JSON 数组），可为空",
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = "[\"/1981620816412020755.html\"]")
            )
    )
    public Result<List<HotGoods>> searchHotGoods(@RequestParam("size") Integer size,
                                                @RequestParam("num")  Integer num,
                                                @RequestParam("unit") String unit,
                                                @RequestParam("max") Integer max,
                                                @RequestBody List<String> uris) {
        return Result.success(hotGoodsService.searchHotGoods(size, num, unit, uris, max));
    }

    /**
     * 分页查询（默认排序）
     *
     * @param page 页码，从 1 开始
     * @param size 每页条数
     * @return 分页结果实体，包含总条数、当前页数据等
     */
    @GetMapping("page")
    @Operation(summary = "分页查询（默认排序）", parameters = {
            @Parameter(name = "page", description = "页码", required = true, example = "1"),
            @Parameter(name = "size", description = "每页条数", required = true, example = "10")
    })
    public Result<DruidPage<List<HotGoods>>> pageList(@RequestParam("page") Integer page,
                                                      @RequestParam("size") Integer size) {
        return Result.success(hotGoodsService.pageList(page, size));
    }

    /**
     * 分页查询（带指定排序字段及升降序）
     *
     * @param page     页码，从 1 开始
     * @param size     每页条数
     * @param sort     排序字段编码（由业务定义，如 1=销量、2=浏览量）
     * @param sortType 排序方式：1-升序，2-降序
     * @return 分页结果实体，已按指定规则排序
     */
    @GetMapping("pageSort")
    @Operation(summary = "分页查询（自定义排序）", parameters = {
            @Parameter(name = "page",     description = "页码",      required = true, example = "1"),
            @Parameter(name = "size",     description = "每页条数",  required = true, example = "10"),
            @Parameter(name = "sort",     description = "排序字段编码", required = true, example = "__time"),
            @Parameter(name = "sortType", description = "排序方式 ASC升序 DESC降序", required = true, example = "DESC")
    })
    public Result<DruidPage<List<HotGoods>>> pageListSort(@RequestParam("page")     Integer page,
                                                          @RequestParam("size")     Integer size,
                                                          @RequestParam("sort")     Integer sort,
                                                          @RequestParam("sortType") Integer sortType) {
        return Result.success(hotGoodsService.pageListSort(page, size, sort, sortType));
    }

    /**
     * 取固定前 N 条热榜商品（按默认热度规则倒序）
     *
     * @param size 前 N 条，N≥1
     * @return 热榜商品列表，size 控制长度
     */
    @GetMapping("top/{size}")
    @Operation(summary = "查询前n条热榜商品", parameters = {
            @Parameter(name = "size", description = "返回条数", required = true, example = "10")
    })
    public Result<List<HotGoods>> top(@PathVariable("size") int size) {
        return Result.success(hotGoodsService.top(size));
    }

    /**
     * 查询全部热榜商品（无分页、无排序，仅用于下拉或列表展示）
     *
     * @return 全量热榜商品列表
     */
    @GetMapping
    @Operation(summary = "查询全部热榜商品（无分页）")
    public Result<List<HotGoods>> list() {
        return Result.success(hotGoodsService.list());
    }

}
