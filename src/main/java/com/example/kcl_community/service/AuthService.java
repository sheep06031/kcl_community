package com.example.kcl_community.service;

import com.example.kcl_community.dto.ApiRespDto;
import com.example.kcl_community.dto.auth.SignUpReqDto;
import com.example.kcl_community.entity.User;
import com.example.kcl_community.entity.UserRole;
import com.example.kcl_community.repository.UserRepository;
import com.example.kcl_community.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Transactional(rollbackFor = Exception.class)
    public ApiRespDto<?> signup(SignUpReqDto signupReqDto) {
        Optional<User> userByEmail = userRepository.getUserByEmail(signupReqDto.getEmail());
        if(userByEmail.isPresent()) return new ApiRespDto<>("failed", "Email has already taken",null);

        try {
            Optional<User> optionalUser = userRepository.addUser(signupReqDto.toEntity(bCryptPasswordEncoder));
            if(optionalUser.isEmpty()) throw new RuntimeException("failed to add user");

            User user = optionalUser.get();

            UserRole userRole = UserRole.builder()
                    .userId(user.getUserId())
                    .roleId(3)
                    .build();

            int addUserRoleResult = userRoleRepository.addUserRole(userRole);
            if (addUserRoleResult != 1 ) {
                throw new RuntimeException("권한 추가에 실패했습니다.");
            }
            Optional<User> fullUser = userRepository.getUserByUserId(user.getUserId());
            return new ApiRespDto<>("success", "회원가입이 성공적으로 완료되었습니다", fullUser);
        } catch (Exception e) {
            return new ApiRespDto<>("failed", "회원가입 중 오류가 발생했습니다", e.getMessage());
        }
    }

}
