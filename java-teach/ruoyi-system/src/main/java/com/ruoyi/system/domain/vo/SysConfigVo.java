package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.system.domain.SysConfig;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/** 参数配置列表返回对象。 */
@Data
public class SysConfigVo {
    private Long configId;
    private String configName;
    private String configKey;
    private String configValue;
    private String configType;
    private String isFrontend;
    private String createBy;
    private String updateBy;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    public static SysConfigVo from(SysConfig config) {
        if (config == null) return null;
        SysConfigVo vo = new SysConfigVo();
        BeanUtils.copyProperties(config, vo);
        return vo;
    }

    public static List<SysConfigVo> fromList(List<SysConfig> configs) {
        return configs == null ? Collections.emptyList()
                : configs.stream().map(SysConfigVo::from).collect(Collectors.toList());
    }
}
