package com.oj_system.factory.oj;

import com.oj_system.pojo.dto.UpdateEmailDTO;

public class UserFactory {
    public static UpdateEmailDTO updateEmail(){
        return UpdateEmailDTO.builder()
                .newEmail("2541545068@qq.com")
                .emailVerificationCode("")
                .build();
    }
    public static String updateAvater(){
        return "sd687fg4g58.png";
    }

}
