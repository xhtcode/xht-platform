package com.xht.framework.core;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * 描述：条件判断断言接口，提供通用有效性校验默认方法 用于  动态条件拼接，
 *
 * @author xht
 **/
public interface ConditionPredicate {

    /**
     * 判断给定的文本是否满足条件（即文本不为空且包含非空白字符）
     *
     * @param text 待判断的文本字符串
     * @return 如果文本不为空且包含非空白字符则返回true，否则返回false
     */
    default boolean condition(String text) {
        return text != null && !text.isBlank();
    }

    /**
     * 判断给定的对象是否不为null
     *
     * @param value 需要判断的对象
     * @return 如果对象不为null则返回true，否则返回false
     */
    default boolean condition(Object value) {
        return Objects.nonNull(value);
    }

    /**
     * 判断集合是否不为空
     *
     * @param collection 待判断的集合
     * @return 集合不为空且不为null时返回true，否则返回false
     */
    default boolean condition(Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    /**
     * 判断给定的Map是否非空且包含元素
     *
     * @param map 待判断的Map对象，类型为Map<?, ?>，允许为null
     * @return 当map不为null且包含至少一个键值对时返回true，否则返回false
     */
    default boolean condition(Map<?, ?> map) {
        return map != null && !map.isEmpty();
    }


    /**
     * 判断给定的数组是否非空且长度大于0
     *
     * @param array 待判断的数组，类型为泛型A的数组
     * @param <A>   数组元素的类型
     * @return 如果数组不为null且长度大于0，返回true；否则返回false
     */
    default <A> boolean condition(A[] array) {
        return array != null && array.length > 0;
    }

}
