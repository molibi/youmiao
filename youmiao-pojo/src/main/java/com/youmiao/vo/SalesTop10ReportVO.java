package com.youmiao.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesTop10ReportVO implements Serializable {

    //商品名称列表，以逗号分隔，例如：猫草冻干棒棒糖,全价主食罐,豆腐猫砂
    private String nameList;

    //销量列表，以逗号分隔，例如：260,215,200
    private String numberList;

}
