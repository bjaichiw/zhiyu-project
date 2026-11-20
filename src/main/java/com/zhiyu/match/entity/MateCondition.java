package com.zhiyu.match.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 择偶条件表
 */
@Data
@TableName("t_mate_condition")
public class MateCondition {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer ageMin;

    private Integer ageMax;

    private Integer heightMin;

    private Integer heightMax;

    private String education;

    private String city;

    private Integer maritalStatus;
}
