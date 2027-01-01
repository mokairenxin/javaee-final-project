package cn.campus.kit.service.impl;

import cn.campus.kit.common.BizException;
import cn.campus.kit.dto.CategoryForm;
import cn.campus.kit.mapper.CategoryMapper;
import cn.campus.kit.service.CategoryService;
import cn.campus.kit.vo.CategoryVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** 只缓存全校共享的分类字典，不缓存决定审批结果的库存。 */
@Service
public class CategoryServiceImpl implements CategoryService {
    private static final String KEY = "campus-kit:categories:v1";
    private static final Logger log = LoggerFactory.getLogger(CategoryServiceImpl.class);
    private final CategoryMapper categories;
    private final ObjectMapper json;
    private final StringRedisTemplate redis;
    private final boolean enabled;

    @Autowired
    public CategoryServiceImpl(CategoryMapper categories, ObjectMapper json,
            StringRedisTemplate redis, @Value("${kit.redis-enabled}") boolean enabled) {
        this.categories = categories;
        this.json = json;
        this.redis = redis;
        this.enabled = enabled;
    }

    @Override
    public List<CategoryVO> list() {
        if (!enabled) return categories.list();
        try {
            var data = redis.opsForValue().get(KEY);
            if (data != null) return json.readValue(data, new TypeReference<List<CategoryVO>>() {});
        } catch (DataAccessException | JsonProcessingException e) {
            log.warn("分类缓存读取失败，回退到 MySQL");
            return categories.list();
        }
        var rows = categories.list();
        try {
            redis.opsForValue().set(KEY, json.writeValueAsString(rows), Duration.ofMinutes(2));
        } catch (DataAccessException | JsonProcessingException e) {
            log.warn("分类缓存写入失败");
        }
        return rows;
    }

    private void evict() {
        if (!enabled) return;
        try {
            redis.delete(KEY);
        } catch (DataAccessException e) {
            log.warn("分类缓存暂时无法清理，将等待过期");
        }
    }

    public CategoryVO get(long id) {
        var item = categories.find(id);
        if (item == null) throw new BizException(404, "分类不存在");
        return item;
    }

    public void create(CategoryForm form) {
        categories.insert(form);
        evict();
    }

    public void update(long id, CategoryForm form) {
        if (categories.update(id, form) == 0) throw new BizException(404, "分类不存在");
        evict();
    }

    public void delete(long id) {
        if (categories.delete(id) == 0) throw new BizException(404, "分类不存在");
        evict();
    }
}
