package org.com.querydsltest.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.com.querydsltest.dto.ChatRoomCreateDTO;
import org.com.querydsltest.dto.ChatRoomDTO;
import org.com.querydsltest.dto.ChatRoomUpdateDTO;
import org.com.querydsltest.repository.ChatRoomQueryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatRoomService {
    private final ChatRoomQueryRepository chatRoomQueryRepository;

    @Transactional(readOnly = true)
    public List<ChatRoomDTO> getRoomsForMember(Long memberId) {
        return chatRoomQueryRepository.findChatRoomsByMemberId(memberId);
    }

    @Transactional
    public void createChatRoom(ChatRoomCreateDTO dto) {
        chatRoomQueryRepository.saveChatRoom(dto);
    }

    @Transactional(readOnly = true)
    public ChatRoomDTO getChatRoomById(Long roomId) {
        return chatRoomQueryRepository.findChatRoomById(roomId)
            .orElseThrow(() -> new RuntimeException("채팅방 없음"));
    }

    @Transactional
    public void updateChatRoomTitle(Long roomId, ChatRoomUpdateDTO dto) {
        chatRoomQueryRepository.updateTitle(roomId, dto.newTitle());
    }

    @Transactional
    public void deleteChatRoom(Long roomId) {
        chatRoomQueryRepository.deleteById(roomId);
    }
}
