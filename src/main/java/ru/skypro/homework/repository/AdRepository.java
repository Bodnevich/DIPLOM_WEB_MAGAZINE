package ru.skypro.homework.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.Ad;

public interface AdRepository extends JpaRepository<Ad, Long> {
    Page<Ad> findByAuthorId(Long authorId, Pageable pageable);
}
