package com.chatbridge.backend.controllers;

import com.chatbridge.backend.entities.Message;
import com.chatbridge.backend.entities.Room;
import com.chatbridge.backend.payload.MessageRequest;
import com.chatbridge.backend.repositories.RoomRepository;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
@Controller
@CrossOrigin("http://localhost:5173")
public class ChatController {

    private final RoomRepository roomRepository;

    public ChatController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @MessageMapping("/sendMessage/{roomId}") // /app/sendMessage/room1
    @SendTo("/topic/room/{roomId}")          // /topic/room/room1
    public Message sendMessage(
            @DestinationVariable String roomId,
            MessageRequest request
    ) {
        Room room = roomRepository.findByRoomId(roomId);

        if (room == null) {
            throw new RuntimeException("Room not found!");
        }

        Message message = new Message();
        message.setContent(request.getContent());
        message.setSender(request.getSender());
        message.setTimestamp(LocalDateTime.now());

        room.getMessageList().add(message);
        roomRepository.save(room);

        return message; // 🔥 broadcast happens here
    }
}





// @Controller
//@CrossOrigin("http://localhost:5173")
//public class ChatController {
//    private RoomRepository roomRepository;
//
//    public ChatController(RoomRepository roomRepository){
//        this.roomRepository = roomRepository;
//    }
//
//    // for sending and receiving messages
//    @MessageMapping("/sendMessage/{roomId}") // /app/sendMessage/roomId
//    @SendTo("topic/room/{roomId}") // subscribe
//    public Message sendMessage(
//            @DestinationVariable String roomId,
//            MessageRequest request
//    ) throws Exception{
//        Room room = roomRepository.findByRoomId(request.getRoomId());
//        Message message = new Message();
//        message.setContent(request.getContent());
//        message.setSender(request.getSender());
//        message.setTimestamp(LocalDateTime.now());
//
//        if(room != null){
//            room.getMessageList().add(message);
//            roomRepository.save(room);
//        }else{
//            throw new RuntimeException("Room not found!");
//        }
//
//        return message;
//    }
//}
