package com.omok.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 회원 정보를 담는 Value Object 클래스
 */
@Getter
@Setter
@NoArgsConstructor
public class MemberVO {
    private Long id;
    private String loginId;
    private String password;
    private String name;
    private String email;
}
