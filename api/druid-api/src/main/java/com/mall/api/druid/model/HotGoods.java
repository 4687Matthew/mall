package com.mall.api.druid.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Transient;

import java.io.Serializable;
import java.util.Date;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "productlog")
public class HotGoods implements Serializable {

    /** 请求ip地址*/
    private String clientip;

    /** 访问uri*/
    private String uri;

    /** 状态*/
    private Long status;

    /** 访问时间*/
    @TableField("__time")
    private Date accessTime;

    @Transient
    private Long count;

}
