package com.nagrik360.backend.config;

import com.nagrik360.backend.Model.Issue;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.GeospatialIndex;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class MongoIndexConfig {

    private final MongoTemplate mongoTemplate;

    public MongoIndexConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @PostConstruct
    public void createIndexes() {

        // ✅ Geospatial index
        mongoTemplate.indexOps(Issue.class)
                .createIndex(new GeospatialIndex("location"));

        // ✅ Single-field indexes
        mongoTemplate.indexOps(Issue.class)
                .createIndex(new Index().on("status", Sort.Direction.ASC));

        mongoTemplate.indexOps(Issue.class)
                .createIndex(new Index().on("category", Sort.Direction.ASC));

        mongoTemplate.indexOps(Issue.class)
                .createIndex(new Index().on("reportedBy", Sort.Direction.ASC));

        mongoTemplate.indexOps(Issue.class)
                .createIndex(new Index().on("assignedTo", Sort.Direction.ASC));

        mongoTemplate.indexOps(Issue.class)
                .createIndex(new Index().on("createdAt", Sort.Direction.DESC));

        // ✅ Compound index
        mongoTemplate.indexOps(Issue.class)
                .createIndex(
                        new Index()
                                .on("city", Sort.Direction.ASC)
                                .on("wardNo", Sort.Direction.ASC)
                );
    }
}
