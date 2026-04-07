package com.example.novel.repository;

import com.example.novel.domain.Novel;
import com.example.novel.domain.NovelTip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface NovelTipRepository extends JpaRepository<NovelTip, Long> {

    @Query("select coalesce(sum(t.amountCoins),0) from NovelTip t where t.novel = :novel")
    BigDecimal sumAmountByNovel(@Param("novel") Novel novel);

    long countByNovel(Novel novel);
}
