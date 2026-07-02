package com.hospital.masterdataservice.repository;

import com.hospital.masterdataservice.domain.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByRoomCode(String roomCode);
    List<Room> findAllByActiveTrue();
    List<Room> findByRoomNameContainingIgnoreCaseOrRoomCodeContainingIgnoreCase(String roomName, String roomCode);
}
