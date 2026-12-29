package org.duckdns.ibooku.repository;

import org.duckdns.ibooku.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    // 동시에 가입한 중복 행이 있어도 조회가 실패하지 않도록 첫 번째 행을 쓴다.
    User findFirstByEmailOrderByIdAsc(String email);

    boolean existsByEmail(String email);
    boolean existsByNickname(String nickname);
}
