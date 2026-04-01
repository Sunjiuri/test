package com.example;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.mybatisflex.core.query.QueryMethods;
import org.apache.ibatis.jdbc.SQL;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @RequestMapping("/")
    String hello() {
        return "Hello World!";
    }

    static class Result {
        private final int left;
        private final int right;
        private final long answer;

        Result(int left, int right, long answer) {
            this.left = left;
            this.right = right;
            this.answer = answer;
        }

        public int getLeft() {
            return left;
        }

        public int getRight() {
            return right;
        }

        public long getAnswer() {
            return answer;
        }
    }

    static class LuckyResult {
        private final String name;
        private final int luckyNumber;
        private final String luckyColor;
        private final String mission;
        private final long checksum;
        private final String date;

        LuckyResult(String name, int luckyNumber, String luckyColor, String mission, long checksum, String date) {
            this.name = name;
            this.luckyNumber = luckyNumber;
            this.luckyColor = luckyColor;
            this.mission = mission;
            this.checksum = checksum;
            this.date = date;
        }

        public String getName() {
            return name;
        }

        public int getLuckyNumber() {
            return luckyNumber;
        }

        public String getLuckyColor() {
            return luckyColor;
        }

        public String getMission() {
            return mission;
        }

        public long getChecksum() {
            return checksum;
        }

        public String getDate() {
            return date;
        }
    }

    static class OrmSqlResult {
        private final String engine;
        private final String sql;

        OrmSqlResult(String engine, String sql) {
            this.engine = engine;
            this.sql = sql;
        }

        public String getEngine() {
            return engine;
        }

        public String getSql() {
            return sql;
        }
    }

    // SQL sample
    @RequestMapping("calc")
    Result calc(@RequestParam int left, @RequestParam int right) {
        MapSqlParameterSource source = new MapSqlParameterSource()
                .addValue("left", left)
                .addValue("right", right);
        return jdbcTemplate.queryForObject("SELECT :left + :right AS answer", source,
                (rs, rowNum) -> new Result(left, right, rs.getLong("answer")));
    }

    @RequestMapping("lucky")
    LuckyResult lucky(@RequestParam(defaultValue = "Coder") String name) {
        String[] colors = {"Blue", "Green", "Orange", "Red", "Teal"};
        String[] missions = {
                "Ship one tiny improvement",
                "Refactor one method",
                "Write one extra test",
                "Delete one dead code block",
                "Help a teammate debug"
        };
        int hash = Math.abs(name.hashCode());
        int luckyNumber = hash % 100 + 1;
        String luckyColor = colors[hash % colors.length];
        String mission = missions[(hash / 7) % missions.length];

        MapSqlParameterSource source = new MapSqlParameterSource()
                .addValue("num", luckyNumber)
                .addValue("name", name);
        Long checksum = jdbcTemplate.queryForObject(
                "SELECT :num * 7 + LENGTH(:name) AS checksum",
                source,
                Long.class);

        return new LuckyResult(
                name,
                luckyNumber,
                luckyColor,
                mission,
                checksum == null ? -1L : checksum,
                LocalDate.now().toString());
    }

    @RequestMapping("orm/sql/mybatis")
    OrmSqlResult mybatisSql(@RequestParam(defaultValue = "dev") String keyword,
                            @RequestParam(defaultValue = "60") int minScore) {
        String sql = new SQL()
                .SELECT("id", "name", "score")
                .FROM("player")
                .WHERE("score >= " + minScore)
                .WHERE("name LIKE '%" + keyword + "%'")
                .ORDER_BY("score DESC")
                .toString();
        return new OrmSqlResult("mybatis", sql);
    }

    @RequestMapping("orm/sql/mybatis-plus")
    OrmSqlResult mybatisPlusSql(@RequestParam(defaultValue = "dev") String keyword,
                                @RequestParam(defaultValue = "60") int minScore) {
        QueryWrapper<Object> wrapper = new QueryWrapper<Object>()
                .select("id", "name", "score")
                .ge("score", minScore)
                .like("name", keyword)
                .orderByDesc("score");
        String selectPart = wrapper.getSqlSelect() == null ? "*" : wrapper.getSqlSelect();
        String sql = "SELECT " + selectPart + " FROM player " + wrapper.getCustomSqlSegment();
        return new OrmSqlResult("mybatis-plus", sql.trim());
    }

    @RequestMapping("orm/sql/mybatis-flex")
    OrmSqlResult mybatisFlexSql(@RequestParam(defaultValue = "dev") String keyword,
                                @RequestParam(defaultValue = "60") int minScore) {
        com.mybatisflex.core.query.QueryWrapper wrapper = com.mybatisflex.core.query.QueryWrapper.create()
                .select("id", "name", "score")
                .from("player")
                .where(QueryMethods.column("score").ge(minScore))
                .and(QueryMethods.column("name").like("%" + keyword + "%"))
                .orderBy(QueryMethods.column("score").desc());
        String sql = wrapper.toSQL();
        if (sql == null || sql.trim().isEmpty()) {
            sql = "SELECT id, name, score FROM player WHERE score >= " + minScore
                    + " AND name LIKE '%" + keyword + "%' ORDER BY score DESC";
        }
        return new OrmSqlResult("mybatis-flex", sql);
    }
}
