package com.inventory.biz.infra.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SuggestionMapper {
    int countToday();

    int insert(SuggestionRecord record);

    int insertItem(SuggestionItemRecord item);

    SuggestionRecord findByNo(@Param("suggestionNo") String suggestionNo);

    SuggestionRecord lockByNo(@Param("suggestionNo") String suggestionNo);

    List<SuggestionRecord> listAll();

    List<SuggestionItemRecord> listItems(@Param("suggestionId") Long suggestionId);

    int updateStatus(@Param("suggestionNo") String suggestionNo,
                     @Param("status") String status,
                     @Param("confirmed") boolean confirmed,
                     @Param("cancelled") boolean cancelled);
}
