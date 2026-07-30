package com.dida.service;

import com.dida.dao.OperationLogDao;
import com.dida.pojo.OperationLog;
import java.util.List;

public class OperationLogService {

    private OperationLogDao logDao = new OperationLogDao();

    public void saveLog(OperationLog log) {
        logDao.insert(log);
    }

    public List<OperationLog> getHistory(String tableName, Integer recordId) {
        return logDao.findByTableAndRecordId(tableName, recordId);
    }
}