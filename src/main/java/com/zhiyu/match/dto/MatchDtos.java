package com.zhiyu.match.dto;

/**
 * 匹配模块出入参
 */
public class MatchDtos {

    /**
     * 推荐/筛选查询条件，均可为空
     */
    public record RecommendQuery(
            Long page,
            Long size,
            Integer ageMin,
            Integer ageMax,
            Integer heightMin,
            Integer heightMax,
            String education,
            String city,
            Integer maritalStatus) {

        public long current() {
            return page == null || page < 1 ? 1 : page;
        }

        public long limit() {
            long size = this.size == null ? 10 : this.size;
            return size < 1 ? 10 : Math.min(size, 50);
        }
    }

    public record LikeVO(boolean liked, boolean matched, Long matchUserId, String tip) {
    }
}
