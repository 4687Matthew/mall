package com.mall.api.druid.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DruidPage<T> {

    // 总记录数
    private Long total;

    // 每页显示数
    private Integer size;

    // 当前页
    private Integer page;

    // 偏移量
    private Long offset;

    // 总页数
    private Long totalPages;

    // 数据集合
    private T data;

    // 排序字段
    private String sort;

    // 排序类型
    private String sortType;

    public DruidPage(Integer page,Integer size,String sort,String sortType){
        this.page=page;
        this.size=size;
        this.sort=sort;
        this.sortType=sortType;

        if(page<=0) this.page = 1;

        this.offset = (long) (this.page - 1) * size;
    }

    public DruidPage(Integer page,Integer size){
        this.page=page;
        this.size=size;

        if(page<=0) this.page = 1;

        this.offset = (long) (this.page - 1) * size;
    }

    public DruidPage<T> Pages(T data,Long total){
        this.data=data;
        this.total=total;
        if(this.total>0){
            this.totalPages = this.total%this.size==0?this.total/this.size:this.total/this.size+1;
        }else {
            this.totalPages = 0L;
        }
        return this;
    }

}
