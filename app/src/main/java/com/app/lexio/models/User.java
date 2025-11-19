package com.app.lexio.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("UserId")
    private int userId;

    @SerializedName("UserName")
    private String userName;

    @SerializedName("Role")
    private String role;


    public int getUserId() { return userId; }
    public String getUserName() { return userName; }

    public String getRole (){  return role;  }


}
