package com.zhiyu.match.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * 资料与认证模块出入参
 */
public class ProfileDtos {

    public record ProfileRequest(
            @NotBlank(message = "昵称不能为空")
            @Size(max = 20, message = "昵称最长 20 个字符")
            String nickname,

            @NotNull(message = "性别不能为空")
            @Min(value = 1, message = "性别取值非法")
            @Max(value = 2, message = "性别取值非法")
            Integer gender,

            @NotNull(message = "出生日期不能为空")
            LocalDate birthday,

            @NotNull(message = "身高不能为空")
            @Min(value = 130, message = "身高需在 130-230cm 之间")
            @Max(value = 230, message = "身高需在 130-230cm 之间")
            Integer height,

            String education,
            String occupation,
            String income,
            String city,

            @NotNull(message = "婚姻状况不能为空")
            Integer maritalStatus,

            @Size(max = 500, message = "自我介绍最长 500 字")
            String intro,

            String avatar) {
    }

    public record MateConditionRequest(
            @NotNull(message = "最小年龄不能为空") @Min(value = 18, message = "年龄下限不得小于 18")
            Integer ageMin,
            @NotNull(message = "最大年龄不能为空") @Max(value = 100, message = "年龄上限不得大于 100")
            Integer ageMax,
            Integer heightMin,
            Integer heightMax,
            String education,
            String city,
            Integer maritalStatus) {
    }

    public record VerifyRequest(
            @NotBlank(message = "真实姓名不能为空") String realName,
            @NotBlank(message = "身份证号不能为空") String idCard,
            @NotBlank(message = "证件照不能为空") String photoUrl) {
    }

    public record PhotoRequest(@NotBlank(message = "图片地址不能为空") String url) {
    }

    public record UserCardVO(
            Long userId,
            String nickname,
            Integer gender,
            Integer age,
            Integer height,
            String education,
            String occupation,
            String income,
            String city,
            Integer maritalStatus,
            String intro,
            String avatar,
            Integer completeness,
            Boolean verified) {
    }

    public record ProfileVO(UserCardVO card,
                            MateConditionRequest condition,
                            List<String> photos) {
    }
}
