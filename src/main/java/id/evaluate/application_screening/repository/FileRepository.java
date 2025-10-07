package id.evaluate.application_screening.repository;

import id.evaluate.application_screening.domain.entity.FileEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileRepository extends MongoRepository<FileEntity, String> {

}
