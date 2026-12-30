package com.ruoyi.teach.domain.model;

import com.ruoyi.common.exception.ServiceException;
import java.util.*;

/** 教学科研资料的字段白名单；数据库名称只能来自这里。 */
public final class AcademicResource {
    public final String key, title, table, idColumn, titleKey;
    public final List<Field> fields;

    public static final class Field {
        public final String key, column, label, type;
        public final boolean required;
        public final int maxLength;
        public final List<String> options;
        private Field(String column, String label, String type, boolean required, int maxLength, String... options) {
            this.column = column;
            this.key = Character.toLowerCase(column.charAt(0)) + column.substring(1);
            this.label = label; this.type = type; this.required = required; this.maxLength = maxLength;
            this.options = Collections.unmodifiableList(Arrays.asList(options));
        }
    }
    private AcademicResource(String key, String title, String table, String idColumn, String titleKey, Field... fields) {
        this.key = key; this.title = title; this.table = table; this.idColumn = idColumn; this.titleKey = titleKey;
        this.fields = Collections.unmodifiableList(Arrays.asList(fields));
    }
    private static Field text(String c, String l, int n, boolean required) { return new Field(c,l,"text",required,n); }
    private static Field memo(String c, String l, int n) { return new Field(c,l,"textarea",false,n); }
    private static Field date(String c, String l, boolean required) { return new Field(c,l,"date",required,10); }
    private static Field number(String c, String l, boolean decimal) { return new Field(c,l,decimal?"decimal":"number",false,0); }
    private static Field choice(String c, String l, String... values) { return new Field(c,l,"select",true,64,values); }
    private static final Map<String, AcademicResource> RESOURCES = new LinkedHashMap<>();
    private static void register(AcademicResource resource) { RESOURCES.put(resource.key, resource); }
    static {
        register(new AcademicResource("student","学生管理","teach_student","Id","studentName",
            text("StudentNo","学号",32,true), text("StudentName","姓名",64,true),
            choice("Gender","性别","未填写","男","女"), text("College","院系",100,false),
            text("Major","专业",100,true), text("ClassName","班级",100,true),
            text("Grade","入学年级（如2026）",4,true), date("EnrollmentDate","入学日期",false),
            text("Phone","联系电话",25,false), text("Email","邮箱",128,false),
            choice("Status","学籍状态","在读","休学","毕业","退学","结业"), memo("Remark","备注",1000)));
        register(new AcademicResource("paper","论文管理","research_paper","paperId","paperTitle",
            text("PaperTitle","论文标题",200,true), text("PaperAuthor","作者",200,true),
            choice("PaperModel","论文类别","普通期刊","核心期刊","CSSCI","SCI","EI","会议论文","学位论文","其他"),
            text("Journal","期刊 / 会议名称",200,true), date("PublishDate","发表日期",true),
            text("PaperCode","论文编号 / DOI",100,false), number("ProjectId","所属项目 ID",false),
            new Field("FileUrl","PDF 全文","file",false,500),
            new Field("IsRepresentative","代表性成果","select",false,1,"0","1"),
            memo("PaperAbstract","摘要",4000), memo("Remark","备注",1000)));
        register(new AcademicResource("patent","专利管理","research_patent","Id","patentName",
            text("PatentName","专利名称",200,true), text("PatentCode","申请号 / 专利号",100,true),
            choice("PatentType","专利类型","发明","实用新型","外观设计"),
            text("Inventor","发明人",200,true), text("Applicant","申请人",200,true),
            date("ApplicationDate","申请日期",true), date("PublishDate","公开日期",false), date("AuthorizationDate","授权日期",false),
            choice("Status","状态","申请中","实审中","已授权","驳回","已失效"),
            text("Organization","所属单位",200,false), memo("Remark","备注",2000)));
        register(new AcademicResource("copyright","软著管理","software_copyright","Id","softwareName",
            text("SoftwareName","软件名称",200,true), text("RegistrationNumber","登记号",100,false),
            text("Version","版本号",45,true), text("Author","著作权人",200,true),
            date("CompletionDate","完成日期",true), date("PublishDate","首次发表日期",false), date("RegistrationDate","登记日期",false),
            choice("Status","状态","审核中","已登记","未通过"), text("Organization","所属单位",200,false), memo("Remark","备注",2000)));
        register(new AcademicResource("course","课程管理","teach_course","Id","courseName",
            text("CourseName","课程名称",128,true), text("CourseCode","课程编号",128,true),
            choice("CourseType","课程类型","必修","选修","公共课","专业课","其他"),
            number("Credit","学分",true), number("TotalHours","总学时",false), text("TeacherName","授课教师",64,true),
            text("Semester","学期",64,true), text("Classroom","上课地点",128,false),
            text("Schedule","时间安排（如周一 1-2节）",255,false), number("MaxStudents","人数上限",false),
            number("CurrentStudents","当前人数",false), choice("Status","状态","0","1"), memo("Remark","备注",255)));
        register(new AcademicResource("schedule","课表文件管理","schedule_table","Id","semesterName",
            text("SemesterName","学期名称",64,true), text("Year","年份",16,true), text("Semester","学期编号",32,true),
            text("TeacherName","教师姓名",64,true), text("FileName","文件名称",255,true),
            new Field("FileUrl","课表文件","file",true,500),
            choice("Status","状态","0","1"), choice("IsCurrent","当前学期课表","0","1"), memo("Remark","备注",255)));
    }
    public static AcademicResource get(String key) {
        AcademicResource resource = RESOURCES.get(key);
        if (resource == null) throw new ServiceException("不支持的功能");
        return resource;
    }
}
