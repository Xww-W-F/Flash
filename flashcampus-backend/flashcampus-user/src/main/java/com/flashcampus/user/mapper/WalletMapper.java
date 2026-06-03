package com.flashcampus.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flashcampus.model.entity.Wallet;
import org.apache.ibatis.annotations.Mapper;

/**
 * 钱包Mapper
 */
@Mapper
public interface WalletMapper extends BaseMapper<Wallet> {
}
