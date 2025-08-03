package org.com.querydsltest.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.com.querydsltest.dto.ChatRoomCreateDTO;
import org.com.querydsltest.dto.ChatRoomDTO;
import org.com.querydsltest.dto.ChatRoomUpdateDTO;
import org.com.querydsltest.service.ChatRoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chatrooms")
public class ChatRoomController {
    private final ChatRoomService chatRoomService;

    // 특정 회원의 채팅방 목록 조회
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<ChatRoomDTO>> getChatRoomsByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(chatRoomService.getRoomsForMember(memberId));
    }

    // 채팅방 생성
    @PostMapping
    public ResponseEntity<Void> createChatRoom(@RequestBody ChatRoomCreateDTO dto) {
        chatRoomService.createChatRoom(dto);
        return ResponseEntity.ok().build();
    }

    // 채팅방 단건 조회
    @GetMapping("/{roomId}")
    public ResponseEntity<ChatRoomDTO> getChatRoom(@PathVariable Long roomId) {
        return ResponseEntity.ok(chatRoomService.getChatRoomById(roomId));
    }

    // 채팅방 제목 수정
    @PutMapping("/{roomId}")
    public ResponseEntity<Void> updateChatRoomTitle(@PathVariable Long roomId,
        @RequestBody ChatRoomUpdateDTO dto) {
        chatRoomService.updateChatRoomTitle(roomId, dto);
        return ResponseEntity.ok().build();
    }

    // 채팅방 삭제
    @DeleteMapping("/{roomId}")
    public ResponseEntity<Void> deleteChatRoom(@PathVariable Long roomId) {
        chatRoomService.deleteChatRoom(roomId);
        return ResponseEntity.ok().build();
    }

}
