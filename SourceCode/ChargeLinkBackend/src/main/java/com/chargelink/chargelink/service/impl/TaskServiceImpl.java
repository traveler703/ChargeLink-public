package com.chargelink.chargelink.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.chargelink.chargelink.domain.Task;
import com.chargelink.chargelink.mapper.TaskMapper;
import com.chargelink.chargelink.service.TaskService;

@Service
public class TaskServiceImpl implements TaskService {
    @Autowired
    private TaskMapper taskMapper;

    @Override
    public List<Task> getAllTask() {
        return taskMapper.getAllTask();
    }

    @Override
    public int addTask(Task task) {
        return taskMapper.addTask(task);
    }

    @Override
    public int updateTask(Task task) {
        return taskMapper.updateTask(task);
    }

    @Override
    public int deleteTask(long id) {
        return taskMapper.deleteTask(id);
    }
}
