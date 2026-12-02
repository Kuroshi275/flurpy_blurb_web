package com.flurpyblurb.repository;

import com.flurpyblurb.model.GameRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GameRunRepository extends JpaRepository<GameRun, UUID> {
}
