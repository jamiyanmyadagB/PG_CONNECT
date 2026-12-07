package com.pgconnect.api.notice.repository;

import com.pgconnect.api.notice.model.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, String> {
    List<Notice> findByPgId(String pgId);
    List<Notice> findByPgIdAndType(String pgId, String type);
}