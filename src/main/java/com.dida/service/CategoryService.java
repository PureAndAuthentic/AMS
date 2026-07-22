package com.dida.service;

import com.dida.dao.CategoryDao;
import com.dida.pojo.Category;
import com.dida.pojo.PageBean;
import java.util.List;

public class CategoryService extends BaseService<Category> {

    private CategoryDao categoryDao = new CategoryDao();

    @Override
    public PageBean<Category> findByPage(int page, int pageSize, String keyword) {
        return categoryDao.findByPage(page, pageSize, keyword);
    }

    @Override
    public Category findById(Integer id) {
        return categoryDao.findById(id);
    }

    @Override
    public void save(Category category) {
        categoryDao.save(category);
    }

    @Override
    public void deleteById(Integer id) {
        categoryDao.deleteById(id);
    }

    public List<Category> findAll() {
        return categoryDao.findAll();
    }
}