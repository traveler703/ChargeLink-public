package com.chargelink.chargelink.service;

import java.util.List;
import com.chargelink.chargelink.domain.Task;

public interface TaskService {

    List<Task> getAllTask();

    int addTask(Task task);

    int updateTask(Task task);

    int deleteTask(long id);
}


