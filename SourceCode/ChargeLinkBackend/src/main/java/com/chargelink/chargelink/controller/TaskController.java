package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.TaskService;
import com.chargelink.chargelink.domain.Task;


// 给控制器加"标签"，在 Swagger UI 中分类显示（比如归为"任务管理"模块）
@Tag(name = "task", description = "用于查询、新增、修改任务的接口")
@RestController
@RequestMapping("/api")  // 统一API路径前缀
public class TaskController {

    @Autowired
    private TaskService taskService;

    // 说明当前接口的功能、返回值含义
    @Operation(summary = "查询所有任务", description = "从数据库中获取所有任务数据，返回任务列表")
    @GetMapping("/tasks")
    public CommonResult<?> getAllTask(){
        return CommonResult.success(taskService.getAllTask());
    }

    //添加任务
    @Operation(summary = "添加新任务", description = "向数据库中添加一个新任务，返回受影响的行数")
    @PostMapping("/tasks") 
    public CommonResult<?> addTask(@RequestBody Task task) {
        return CommonResult.success(taskService.addTask(task));
    }

    
   //更新任务内容
    @Operation(summary = "更新任务信息", description = "根据任务ID更新任务的详细信息，返回受影响的行数")
    @PutMapping("/tasks/{id}")
    public CommonResult<?> updateTask(@PathVariable long id, @RequestBody Task task) {
        task.setId(id);
        return CommonResult.success(taskService.updateTask(task));
    }


    //删除任务
    @Operation(summary = "删除任务", description = "根据任务ID删除指定任务，返回受影响的行数")
    @DeleteMapping("/tasks/{id}")
    public CommonResult<?> deleteTask(@PathVariable long id) {
        return CommonResult.success(taskService.deleteTask(id));
    }
}