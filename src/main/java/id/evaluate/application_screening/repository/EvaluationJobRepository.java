package id.evaluate.application_screening.repository;

import id.evaluate.application_screening.domain.entity.EvaluationJob;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationJobRepository extends MongoRepository<EvaluationJob, String> {

}
