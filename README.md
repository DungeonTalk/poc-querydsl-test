# poc-querydsl-test

## QueryDSL 활용을 위한 샘플 프로젝트

### 1. build.gradle
```
plugins {
	id 'java'
	id 'org.springframework.boot' version '3.4.0'
	id 'io.spring.dependency-management' version '1.1.7'
}

group = 'org.com'
version = '0.0.1-SNAPSHOT'

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

configurations {
	compileOnly {
		extendsFrom annotationProcessor
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation 'org.springframework.boot:spring-boot-starter-web'
	compileOnly 'org.projectlombok:lombok'
	developmentOnly 'org.springframework.boot:spring-boot-devtools'
	annotationProcessor 'org.projectlombok:lombok'
	testImplementation 'org.springframework.boot:spring-boot-starter-test'
	testRuntimeOnly 'org.junit.platform:junit-platform-launcher'

	implementation 'org.springframework.boot:spring-boot-starter-data-jpa'

	// PostgreSQL
	runtimeOnly 'org.postgresql:postgresql'

	/* querydsl */
	implementation 'io.github.openfeign.querydsl:querydsl-jpa:6.10.1'
	annotationProcessor 'io.github.openfeign.querydsl:querydsl-apt:6.10.1:jpa'
	annotationProcessor "jakarta.annotation:jakarta.annotation-api"
	annotationProcessor "jakarta.persistence:jakarta.persistence-api"

}

// querydsl
def querydslSrcDir = 'src/main/generated'
clean {
	delete file(querydslSrcDir)
}
tasks.withType(JavaCompile) {
	options.generatedSourceOutputDirectory = file(querydslSrcDir)
}

tasks.named('test') {
	useJUnitPlatform()
}

// querydsl
compileJava.dependsOn('clean')

```

<br/>

### 2. gradle > other > compileJava

- complieJava 를 빌드합니다.

<img width="278" height="539" alt="image" src="https://github.com/user-attachments/assets/23270b1f-e13d-412a-a886-c72f7ac144aa" />

<br/>

### 3. generated 생성 여부 및 Q클래스 생성 여부 확인

- QClass가 생성되어야 QueryDSL 활용이 가능합니다.

<img width="452" height="494" alt="image" src="https://github.com/user-attachments/assets/1ba6b41d-85c9-45d4-9c01-be0fd258cb61" />

<img width="452" height="494" alt="image" src="https://github.com/user-attachments/assets/5574be51-172e-4e58-89ae-4355aeddd4f6" />

<br/>

### 4. 활용 예시 - 특정 유저가 참여한 채팅방 목록 조회하기 (QueryDSL 사용)
```java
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
```

<br/>

### 5. gitIgnore에 QueryDsl의 QClass 생성 경로 추가
<img width="586" height="78" alt="image" src="https://github.com/user-attachments/assets/7ae5b001-7a17-493c-9ba1-58ceb09c0d82" />


