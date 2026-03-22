package com.chargelink.chargelink.mapper;

import java.util.List;
import com.chargelink.chargelink.domain.Task;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskMapper {
    List<Task> getAllTask();
    
    int addTask(Task task);

    int updateTask(Task task);

    int deleteTask(long id);
}

