package cn.campus.kit.mapper;

import cn.campus.kit.dto.LoanQuery;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

/** 不依赖外部数据库，解析实际映射文件并验证动态 SQL 分支。 */
class LoanMapperTest {
    private static final Configuration config = new Configuration();

    @BeforeAll
    static void loadXml() throws IOException {
        String xml = "mapper/LoanMapper.xml";
        try (var input = Resources.getResourceAsStream(xml)) {
            new XMLMapperBuilder(input, config, xml, config.getSqlFragments()).parse();
        }
    }

    private BoundSql search(Long owner, LoanQuery query) {
        var params = new HashMap<String, Object>();
        params.put("owner", owner);
        params.put("q", query);
        params.put("offset", 0);
        params.put("limit", 10);
        return config.getMappedStatement(LoanMapper.class.getName() + ".search").getBoundSql(params);
    }

    @Test
    void studentQueryRestrictsOwnerAndEscapesWildcards() {
        var bound = search(2L, new LoanQuery(" CAM_1%!", "PENDING", "dueDate", "asc"));
        String sql = bound.getSql().replaceAll("\\s+", " ");
        assertTrue(sql.contains("l.user_id = ?"));
        assertTrue(sql.contains("l.status = ?"));
        assertTrue(sql.contains("ORDER BY l.due_date ASC"));
        assertFalse(sql.contains("CAM_1"));
        assertEquals("%CAM!_1!%!!%", bound.getAdditionalParameter("pattern"));
    }

    @Test
    void adminCanListAllLoansWithDefaultOrdering() {
        var bound = search(null, new LoanQuery(null, null, null, null));
        String sql = bound.getSql().replaceAll("\\s+", " ");
        assertFalse(sql.contains("l.user_id = ?"));
        assertFalse(sql.contains(" LIKE "));
        assertTrue(sql.contains("ORDER BY l.id DESC"));
    }
}
