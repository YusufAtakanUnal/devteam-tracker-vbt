package com.teamtracker.vbt.dto.response;

import com.teamtracker.vbt.model.Role;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;

    // Kullanicinin uye oldugu projeler (bos ise hicbir projede degil)
    private List<String> projectNames;
}
