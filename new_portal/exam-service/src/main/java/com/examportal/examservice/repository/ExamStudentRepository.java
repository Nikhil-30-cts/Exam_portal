package com.examportal.examservice.repository;

import com.examportal.examservice.entity.ExamStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ExamStudentRepository extends JpaRepository<ExamStudent, Long> {
    
    List<ExamStudent> findByExamId(Long examId);
    List<ExamStudent> findByStudentId(Long studentId);
    
    @Query("SELECT es.examId FROM ExamStudent es WHERE es.studentId = :studentId")
    List<Long> findExamIdsByStudentId(@Param("studentId") Long studentId);
    
    @Query("SELECT COUNT(es) > 0 FROM ExamStudent es WHERE es.examId = :examId")
    boolean hasSelectivePublishing(@Param("examId") Long examId);
    
    boolean existsByExamIdAndStudentId(Long examId, Long studentId);
    
    @Modifying
    @Transactional
    void deleteByExamId(Long examId);
}