package org.com.querydsltest.repository;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.com.querydsltest.dto.ChatRoomCreateDTO;
import org.com.querydsltest.dto.ChatRoomDTO;
import org.com.querydsltest.entity.ChatRoom;
import org.com.querydsltest.entity.ChatRoomMember;
import org.com.querydsltest.entity.Member;
import org.com.querydsltest.entity.QChatRoom;
import org.com.querydsltest.entity.QChatRoomMember;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ChatRoomQueryRepository {

    private final JPAQueryFactory queryFactory;
    private final EntityManager em;
    private final QChatRoom chatRoom = QChatRoom.chatRoom;
    private final QChatRoomMember chatRoomMember = QChatRoomMember.chatRoomMember;

    // 회원 기준 채팅방 조회
    public List<ChatRoomDTO> findChatRoomsByMemberId(Long memberId) {
        QChatRoom chatRoom = QChatRoom.chatRoom;
        QChatRoomMember chatRoomMember = QChatRoomMember.chatRoomMember;

        return queryFactory
            .select(Projections.constructor(ChatRoomDTO.class,
                chatRoom.id,
                chatRoom.title
            ))
            .from(chatRoomMember)
            .join(chatRoomMember.chatRoom, chatRoom)
            .where(chatRoomMember.member.id.eq(memberId))
            .fetch();
    }

    // 채팅방 저장
    public void saveChatRoom(ChatRoomCreateDTO dto) {
        ChatRoom newRoom = ChatRoom.builder()
            .title(dto.title())
            .build();
        em.persist(newRoom);

        ChatRoomMember crm = ChatRoomMember.builder()
            .chatRoom(newRoom)
            .member(Member.builder()
                .id(dto.memberId()).build()) // 참조만
            .build();
        em.persist(crm);
    }

    // 단건 조회
    public Optional<ChatRoomDTO> findChatRoomById(Long roomId) {
        ChatRoomDTO result = queryFactory
            .select(Projections.constructor(ChatRoomDTO.class,
                chatRoom.id,
                chatRoom.title
            ))
            .from(chatRoom)
            .where(chatRoom.id.eq(roomId))
            .fetchOne();

        return Optional.ofNullable(result);
    }

    // 제목 수정
    public void updateTitle(Long roomId, String newTitle) {
        queryFactory.update(chatRoom)
            .set(chatRoom.title, newTitle)
            .where(chatRoom.id.eq(roomId))
            .execute();
    }

    // 삭제
    public void deleteById(Long roomId) {
        queryFactory.delete(chatRoom)
            .where(chatRoom.id.eq(roomId))
            .execute();
    }

}
