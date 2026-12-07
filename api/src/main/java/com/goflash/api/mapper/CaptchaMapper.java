package com.goflash.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.goflash.api.entity.Captcha;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CaptchaMapper extends BaseMapper<Captcha> {
}
