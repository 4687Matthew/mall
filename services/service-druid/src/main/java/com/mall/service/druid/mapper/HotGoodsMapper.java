package com.mall.service.druid.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.api.druid.model.HotGoods;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface HotGoodsMapper extends BaseMapper<HotGoods> {


    @Select("SELECT clientip,uri,__time as accesstime FROM productlog LIMIT #{size}")
    List<HotGoods> top(@Param("size") int size);


    @Select("SELECT clientip,uri,__time as accesstime FROM productlog LIMIT #{size} offset #{offset}")
    List<HotGoods> pageList(@Param("offset") Long offset,@Param("size") Integer size);

    @Select("SELECT clientip,uri,__time as accesstime FROM productlog ORDER BY ${sort} ${sortType} LIMIT #{size} offset #{offset}")
    List<HotGoods> pageListSort(@Param("offset") Long offset,@Param("size") Integer size,@Param("sort") Integer sort,@Param("sortType") Integer sortType);

    @Select("SELECT clientip,uri,__time as accesstime FROM productlog where __time >= TIMESTAMP '${formatOffsetTime}' LIMIT #{size}")
    List<HotGoods> search(@Param("size") Integer size,@Param("formatOffsetTime") String formatOffsetTime);

    @Select("SELECT clientip,uri,__time as accesstime FROM productlog where __time >= TIMESTAMP '${formatOffsetTime}' AND uri NOT IN('${uris}') LIMIT #{size}")
    List<HotGoods> searchExclude(@Param("size") Integer size,@Param("formatOffsetTime") String formatOffsetTime,@Param("uris") String uris);

    @Select("SELECT uri,SUM(\"count\") AS sum_count FROM productlog where __time >= TIMESTAMP '${formatOffsetTime}' AND uri NOT IN('${uris}') GROUP BY uri HAVING SUM(\"count\")>=#{max} ORDER BY sum_count DESC LIMIT #{size}")
    @Results({
            @Result(column = "uri", property = "uri"),
            @Result(column = "sum_count", property = "count")
    })
    List<HotGoods> searchHotGoods(@Param("size") Integer size,@Param("formatOffsetTime") String formatOffsetTime,@Param("uris") String uris,@Param("max") Integer max);
}
