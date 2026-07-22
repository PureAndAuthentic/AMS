package com.dida.service;

import com.dida.dao.SupplierDao;
import com.dida.pojo.PageBean;
import com.dida.pojo.Supplier;
import java.util.List;

public class SupplierService extends BaseService<Supplier> {

    private SupplierDao supplierDao = new SupplierDao();

    @Override
    public PageBean<Supplier> findByPage(int page, int pageSize, String keyword) {
        return supplierDao.findByPage(page, pageSize, keyword);
    }

    @Override
    public Supplier findById(Integer id) {
        return supplierDao.findById(id);
    }

    @Override
    public void save(Supplier supplier) {
        supplierDao.save(supplier);
    }

    @Override
    public void deleteById(Integer id) {
        supplierDao.deleteById(id);
    }

    public List<Supplier> findByKeyword(String keyword) {
        return supplierDao.findByKeyword(keyword);
    }
}