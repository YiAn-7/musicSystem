package com.qst.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qst.domain.entity.Log;
import com.qst.domain.entity.Mess;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
public interface LogService extends IService<Log> {

    Mess getLog(Integer pn, Integer size);
}
