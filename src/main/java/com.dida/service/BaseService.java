package com.dida.service;

import com.dida.pojo.PageBean;

/**
 * Service 层抽象基类
 * 定义业务层标准方法，子类必须实现
 */
public abstract class BaseService<T> {

    /**
     * 根据 ID 查询单条记录
     */
    public abstract T findById(Integer id);

    /**
     * 保存（新增或更新）
     */
    public abstract void save(T entity);

    /**
     * 根据 ID 删除（物理或逻辑）
     */
    public abstract void deleteById(Integer id);

    /**
     * 分页查询（带关键词）
     */
    public abstract PageBean<T> findByPage(int page, int pageSize, String keyword);
}