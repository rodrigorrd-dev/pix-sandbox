package br.com.pixmanager.dictgateway.infrastructure.persistence.repository;

import br.com.pixmanager.dictgateway.infrastructure.persistence.entity.DictEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface DictEntryRepository extends JpaRepository<DictEntryEntity, String> {

    @Modifying(clearAutomatically = true)
    @Query(value = "INSERT INTO dict_entry (key, key_type, cid, ispb, branch, account_number, account_type, owner_document, "
            + "owner_name, registered_at) VALUES (:key, :keyType, :cid, :ispb, :branch, :account, :accountType, :document, "
            + ":name, :registeredAt) ON CONFLICT DO NOTHING", nativeQuery = true)
    int insertIfAbsent(@Param("key") String key, @Param("keyType") String keyType, @Param("cid") String cid,
                       @Param("ispb") String ispb, @Param("branch") String branch, @Param("account") String account,
                       @Param("accountType") String accountType, @Param("document") String document, @Param("name") String name,
                       @Param("registeredAt") Instant registeredAt);

    @Modifying(clearAutomatically = true)
    @Query("delete from DictEntryEntity e where e.key = :key")
    void removeByKey(@Param("key") String key);
}
