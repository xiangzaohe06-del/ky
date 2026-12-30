package com.ruoyi.common.core.page;

import java.io.Serializable;
import java.util.List;

/**
 * 表格分页数据对象
 * 
 * @author ruoyi
 */
public class TableDataPageResult implements Serializable
{
    private static final long serialVersionUID = 1L;


    /** 消息状态码 */
    private int code;

    /** 消息 */
    private String msg;

    /** 消息内容 */
    private PagedResult<?> data;

    /**
     * 表格数据对象
     */
    public TableDataPageResult()
    {
    }

    /**
     * 分页
     *
     * @param code 消息状态
     * @param msg 消息
     * @param data 分页数据
     */
    public TableDataPageResult(int code, String msg, PagedResult data)
    {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }


    public PagedResult<?> getData()
    {
        return data;
    }

    public void setData(PagedResult<?> data)
    {
        this.data = data;
    }

    public int getCode()
    {
        return code;
    }

    public void setCode(int code)
    {
        this.code = code;
    }

    public String getMsg()
    {
        return msg;
    }

    public void setMsg(String msg)
    {
        this.msg = msg;
    }

}
