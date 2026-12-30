package com.ruoyi.common.core.page;


import com.ruoyi.common.utils.MapstructUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Paging<T> {

	private long total;

	private List<T> rows;

	public <VO> Paging<VO> to(Class<VO> voClass) {
		return MapstructUtils.convert(this, voClass);
	}

	public static <VO> Paging<VO> empty() {
		return new Paging<>(0, Collections.emptyList());
	}

}