package com.ruoyi;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.teach.service.impl.HomeworkFiles;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HomeworkFilesTests {
    private final JdbcTemplate jdbc=mock(JdbcTemplate.class);
    private final HomeworkFiles files=new HomeworkFiles(jdbc);
    @Test void unknownOrInvalidReceiptCannotDownloadPrivateAttachments() {
        String id=String.join("",Collections.nCopies(32,"a")),token=String.join("",Collections.nCopies(64,"b"));
        assertThrows(ServiceException.class,()->files.studentFile("invalid",id)); verifyNoInteractions(jdbc);
        when(jdbc.queryForList(anyString(),any(Object[].class))).thenReturn(Collections.emptyList());
        assertThrows(ServiceException.class,()->files.studentFile(token,id));
    }
    @Test void attachedFileCannotBeDeletedEvenWithStaleStagedMetadata() {
        Map<String,Object> stale=new HashMap<>(); stale.put("FileId","file"); stale.put("Attached",0);
        Map<String,Object> current=new HashMap<>(); current.put("FileId","file"); current.put("Attached",1);
        when(jdbc.queryForList(anyString(),any(Object[].class))).thenReturn(Collections.singletonList(current));
        assertThrows(ServiceException.class,()->files.deleteStaged(stale));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }
    @Test void rejectsEmptyAndOverLimitFilesBeforeWriting() {
        assertThrows(ServiceException.class,()->files.store(new MockMultipartFile("file","a.txt","text/plain",new byte[0]),null,null));
        assertThrows(ServiceException.class,()->files.store(new MockMultipartFile("file","a.txt","text/plain",new byte[10*1024*1024+1]),null,null));
        verifyNoInteractions(jdbc);
    }
    @Test void attachmentStorageIsOutsidePublicProfileAndRejectsTraversal(@TempDir Path temporary) throws Exception {
        String original=RuoYiConfig.getProfile(); RuoYiConfig config=new RuoYiConfig(); config.setProfile(temporary.resolve("uploads").toString());
        try {
            String stored=String.join("",Collections.nCopies(32,"a"))+".txt";
            Path privatePath=temporary.resolve("homework-files"); Files.createDirectories(privatePath); Files.write(privatePath.resolve(stored),new byte[]{65});
            Map<String,Object> file=new HashMap<>(); file.put("StorageName",stored);
            assertEquals(privatePath.resolve(stored),files.path(file)); assertFalse(files.path(file).startsWith(temporary.resolve("uploads")));
            file.put("StorageName","../uploads/a.txt"); assertThrows(ServiceException.class,()->files.path(file));
        } finally { config.setProfile(original); }
    }
}
