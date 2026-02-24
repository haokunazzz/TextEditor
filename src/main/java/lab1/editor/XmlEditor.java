package lab1.editor;

import java.util.List;

/**
 * XmlEditor 提供基于元素 id 的编辑能力，满足 Lab2 的 XML 命令需求。
 * 存储结构采用 DOM（树形），所有元素必须拥有唯一 id，且不允许混合内容。
 */
public interface XmlEditor extends Editor {

    /** 获取 XML 声明，例如 <?xml version="1.0" encoding="UTF-8"?> */
    String getXmlDeclaration();

    /** 根元素的标签名 */
    String getRootTag();

    /** 根元素 id（不可修改与删除）*/
    String getRootId();

    /** 是否启用日志（来自根元素属性 log="true"）*/
    @Override
    boolean isLoggingEnabled();

    /** 设置日志开关（更新根元素属性 log）*/
    @Override
    void setLoggingEnabled(boolean enabled);

    /**
     * 在目标元素之前插入同级新元素
     * @param tag 新元素标签
     * @param newId 新元素唯一 id
     * @param targetId 目标元素 id（同级定位）
     * @param text 可选文本内容（若存在子元素则禁止设置）
     */
    void insertBefore(String tag, String newId, String targetId, String text);

    /**
     * 作为子元素追加到指定父元素下
     */
    void appendChild(String tag, String newId, String parentId, String text);

    /** 修改元素 id（不可修改根）*/
    void editId(String oldId, String newId);

    /** 修改元素文本（元素不能同时拥有子元素）*/
    void editText(String elementId, String text);

    /** 删除元素（不可删除根）*/
    void deleteElement(String elementId);

    /** 按要求输出树形结构字符 */
    List<String> printTree();
}
