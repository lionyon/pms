package com.pms.common.base;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.common.model.PageQuery;
import com.pms.common.model.PageResult;
import com.pms.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
public class BaseController<S extends IService<T>, T> {

    @Autowired
    protected S baseService;

    @GetMapping("/{id}")
    public Result<T> getById(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        T entity = baseService.getById(id);
        return entity != null ? Result.success(entity) : Result.fail("数据不存在");
    }

    @GetMapping("/list")
    public Result<List<T>> list(T entity) {
        QueryWrapper<T> wrapper = new QueryWrapper<>(entity);
        return Result.success(baseService.list(wrapper));
    }

    @GetMapping("/page")
    public Result<PageResult<T>> page(PageQuery pageQuery, T entity) {
        Page<T> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        QueryWrapper<T> wrapper = new QueryWrapper<>(entity);
        Page<T> result = baseService.page(page, wrapper);
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setList(result.getRecords());
        pageResult.setTotal(result.getTotal());
        pageResult.setPageNum(pageQuery.getPageNum());
        pageResult.setPageSize(pageQuery.getPageSize());
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<T> add(@Valid @RequestBody T entity) {
        if (entity == null) {
            return Result.fail("参数不能为空");
        }
        baseService.save(entity);
        return Result.success(entity);
    }

    @PutMapping
    public Result<T> update(@Valid @RequestBody T entity) {
        if (entity == null) {
            return Result.fail("参数不能为空");
        }
        baseService.updateById(entity);
        return Result.success(entity);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (id == null) {
            return Result.fail("ID不能为空");
        }
        boolean removed = baseService.removeById(id);
        return removed ? Result.success() : Result.fail("删除失败");
    }

    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.fail("ID列表不能为空");
        }
        boolean removed = baseService.removeByIds(ids);
        return removed ? Result.success() : Result.fail("批量删除失败");
    }
}