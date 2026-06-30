package com.example.userapi.repository;

import com.example.userapi.domain.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findTop20ByUserEmailOrderByCreatedDateDesc(String userEmail);
}
