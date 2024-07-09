package org.matswuuu.user.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoCollection;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.bson.UuidRepresentation;
import org.jetbrains.annotations.NotNull;
import org.matswuuu.user.data.User;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractReactiveMongoConfiguration;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.Objects;

@Configuration
@ConfigurationProperties("database")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MongoConfiguration extends AbstractReactiveMongoConfiguration {

    String database;
    String url;
    String password;
    String username;

    @NotNull
    @Override
    protected String getDatabaseName() {
        return database;
    }

    @NotNull
    @Override
    public MongoClient reactiveMongoClient() {
        var url = this.url.replace("%USER%", username)
                .replace("%PASSWORD%", password)
                .replace("%DATABASE%", database);
        var settings = MongoClientSettings.builder()
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .applyConnectionString(new ConnectionString(url))
                .build();
        return createReactiveMongoClient(settings);
    }

    @Bean
    public MongoCollection<Document> playersCollection(ReactiveMongoTemplate reactiveMongoTemplate) {
        var collectionName = reactiveMongoTemplate.getCollectionName(User.class);
        Objects.requireNonNull(collectionName, "Missing @Document annotation with specified collection");

        var collections = reactiveMongoTemplate.getCollectionNames().collectList().block();
        var mono = collections.contains(collectionName) ?
                reactiveMongoTemplate.getCollection(collectionName) :
                reactiveMongoTemplate.createCollection(collectionName);

        return mono.block();
    }

}
