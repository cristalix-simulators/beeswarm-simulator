package org.matswuuu.user.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoCollection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.bson.UuidRepresentation;
import org.jetbrains.annotations.NotNull;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.converter.item.AbstractItemToStringConverter;
import org.matswuuu.user.mongo.converter.item.StringToAbstractItemConverter;
import org.matswuuu.user.mongo.converter.item.StringToAbstractShopItemConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.ValueConverterRegistry;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.ReactiveMongoDatabaseFactory;
import org.springframework.data.mongodb.config.AbstractReactiveMongoConfiguration;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;

import java.util.*;

@Configuration
@ConfigurationProperties("database")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MongoConfiguration extends AbstractReactiveMongoConfiguration {

    final ApplicationContext context;
    final ItemService itemService;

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
    public MongoCustomConversions customConversions(ApplicationContext context) {
        var converters = new ArrayList<>(){{
            addAll(context.getBeansWithAnnotation(ReadingConverter.class).values());
            addAll(context.getBeansWithAnnotation(WritingConverter.class).values());
        }};

        return new MongoCustomConversions(converters);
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
