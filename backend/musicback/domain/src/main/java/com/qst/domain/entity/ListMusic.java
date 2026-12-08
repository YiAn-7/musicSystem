package com.qst.domain.entity;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 
 * </p>
 *
 * @author student
 * @since 2022-03-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ListMusic对象", description="")
public class ListMusic implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer music;

    private Integer listid;


}
