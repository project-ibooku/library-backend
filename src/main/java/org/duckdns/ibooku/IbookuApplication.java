package org.duckdns.ibooku;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// 로그인은 UserService가 처리하므로 기본 사용자와 임시 비밀번호를 만들지 않는다.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class IbookuApplication {

	public static void main(String[] args) {
		SpringApplication.run(IbookuApplication.class, args);
	}

}
