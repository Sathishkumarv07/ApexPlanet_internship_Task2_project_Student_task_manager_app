package com.example.studenttaskmanager.api;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Body;

public interface ApiService {
    @GET("todos")
    Call<List<TaskDto>> getTasks();

    @POST("todos")
    Call<TaskDto> createTask(@Body TaskDto task);

    @GET("users/fs-opensource")
    Call<GithubUser> getGithubUser();
}
