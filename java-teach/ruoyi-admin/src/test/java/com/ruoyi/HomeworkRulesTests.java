package com.ruoyi;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.teach.domain.dto.bo.HomeworkRequest;
import com.ruoyi.teach.service.impl.HomeworkFiles;
import com.ruoyi.teach.service.impl.HomeworkRules;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class HomeworkRulesTests {
    private HomeworkRequest valid() {
        HomeworkRequest r=new HomeworkRequest(); r.setCourseId(1L); r.setClassName("测试班"); r.setTitle("课程作业"); r.setDescription("完成第1章练习"); r.setDueAt("2027-01-01 23:59:00"); return r;
    }
    private Map<String,Object> map(Object... values) { Map<String,Object> result=new HashMap<>(); for(int i=0;i<values.length;i+=2) result.put((String)values[i],values[i+1]); return result; }
    @Test void validatesAssignmentRequiredFieldsAndScoreBounds() {
        HomeworkRules.validate(valid());
        HomeworkRequest r=valid(); r.setCourseId(null); assertThrows(ServiceException.class,()->HomeworkRules.validate(r));
        r.setCourseId(1L); r.setDescription(" "); assertThrows(ServiceException.class,()->HomeworkRules.validate(r));
        r.setDescription("题目"); r.setMaxScore(BigDecimal.ZERO); assertThrows(ServiceException.class,()->HomeworkRules.validate(r));
        r.setMaxScore(new BigDecimal("100.01")); assertThrows(ServiceException.class,()->HomeworkRules.validate(r));
        r.setMaxScore(new BigDecimal("20")); HomeworkRules.validate(r);
    }
    @Test void rejectsInvalidDatesAndAttachmentIds() {
        assertThrows(ServiceException.class,()->HomeworkRules.dateTime("2026-02-30 12:00:00"));
        assertThrows(ServiceException.class,()->HomeworkRules.dateTime("not-a-date"));
        assertThrows(ServiceException.class,()->HomeworkRules.ids(Collections.singletonList("../../etc/passwd")));
        String id=String.join("",Collections.nCopies(32,"a"));
        assertThrows(ServiceException.class,()->HomeworkRules.ids(Arrays.asList(id,id)));
        assertThrows(ServiceException.class,()->HomeworkRules.ids(Collections.nCopies(6,id)));
        assertEquals(1,HomeworkRules.ids(Collections.singletonList(id)).size());
    }
    @Test void returningAllowsTimedRevisionAfterClosingButNeverAfterCancellation() {
        assertTrue(HomeworkRules.canSubmit(map("state","open"),map("state","pending")));
        assertTrue(HomeworkRules.canSubmit(map("state","late"),map("state","submitted")));
        assertFalse(HomeworkRules.canSubmit(map("state","closed"),map("state","submitted")));
        assertFalse(HomeworkRules.canSubmit(map("state","open"),map("state","reviewed")));
        assertTrue(HomeworkRules.canSubmit(map("state","closed"),map("state","returned","canRevise",1)));
        assertFalse(HomeworkRules.canSubmit(map("state","open"),map("state","returned","canRevise",0)));
        assertFalse(HomeworkRules.canSubmit(map("state","cancelled"),map("state","returned","canRevise",true)));
    }
    @Test void gradeCanBeZeroAndCannotExceedAssignmentMaximum() {
        HomeworkRules.score(BigDecimal.ZERO,new BigDecimal("20")); HomeworkRules.score(new BigDecimal("20"),new BigDecimal("20"));
        for(BigDecimal score:Arrays.asList(null,new BigDecimal("-1"),new BigDecimal("20.01"),new BigDecimal("1.001")))
            assertThrows(ServiceException.class,()->HomeworkRules.score(score,new BigDecimal("20")));
    }
    @Test void validatesReceiptAndSafeFileFormats() {
        assertThrows(ServiceException.class,()->HomeworkRules.token("short"));
        assertEquals("pdf",HomeworkFiles.extension("C:\\fakepath\\作业.PDF"));
        assertEquals("zip",HomeworkFiles.extension("source.zip"));
        for(String file:Arrays.asList("program.exe","page.html","bad\r\n.pdf","")) assertThrows(ServiceException.class,()->HomeworkFiles.extension(file));
    }
}
