package com.qst.domain.service.impl;

import com.qst.domain.entity.Log;
import com.qst.domain.mapper.LogMapper;
import com.qst.domain.service.LogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements LogService {

}
