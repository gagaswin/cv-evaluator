package com.ai.cv_evaluator.repository;

import com.ai.cv_evaluator.model.entity.EvaluationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationJobRepository extends JpaRepository<EvaluationJob, Integer> {
}
