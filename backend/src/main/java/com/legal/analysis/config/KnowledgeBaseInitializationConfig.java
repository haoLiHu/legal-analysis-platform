package com.legal.analysis.config;

import com.legal.analysis.entity.LegalCorpus;
import com.legal.analysis.mapper.LegalCorpusMapper;
import com.legal.analysis.service.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 知识库初始化配置类
 * 在应用启动时自动加载示例的法律知识数据
 */
@Configuration
public class KnowledgeBaseInitializationConfig {

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeBaseInitializationConfig.class);

    @Autowired
    private LegalCorpusMapper legalCorpusMapper;

    @Autowired
    private EmbeddingService embeddingService;

    @Bean
    public ApplicationRunner initializeKnowledgeBase() {
        return args -> {
            try {
                // 检查知识库是否已初始化
                long count = legalCorpusMapper.selectCount(null);
                if (count > 0) {
                    logger.info("知识库已初始化，共有 {} 条记录", count);
                    return;
                }

                logger.info("开始初始化知识库...");

                // 创建示例法律知识
                List<LegalCorpus> sampleData = createSampleLegalKnowledge();

                // 保存示例数据
                int inserted = 0;
                for (LegalCorpus corpus : sampleData) {
                    try {
                        // 生成向量
                        float[] embedding = embeddingService.generateEmbedding(corpus.getContent());
                        String embeddingStr = embeddingService.embeddingToString(embedding);
                        corpus.setEmbedding(embeddingStr);

                        legalCorpusMapper.insert(corpus);
                        inserted++;
                        logger.debug("已初始化语料库记录: {}", corpus.getTitle());
                    } catch (Exception e) {
                        logger.warn("初始化语料库记录失败: {}, 错误: {}", corpus.getTitle(), e.getMessage());
                    }
                }

                logger.info("知识库初始化完成，共插入 {} 条记录", inserted);
            } catch (Exception e) {
                logger.error("知识库初始化失败: {}", e.getMessage(), e);
            }
        };
    }

    /**
     * 创建示例法律知识数据
     */
    private List<LegalCorpus> createSampleLegalKnowledge() {
        List<LegalCorpus> data = new ArrayList<>();

        // 示例1：民法典合同编
        data.add(createCorpus(
            "民法典合同编 - 合同的定义",
            "合同是民事主体之间设立、变更、终止民事法律关系的协议。依法成立的合同，受法律保护。" +
            "依法成立的合同，仅对合同当事人具有约束力，但法律另有规定的除外。",
            "民法典",
            "合同法",
            "[\"合同\", \"定义\", \"民事法律关系\"]"
        ));

        // 示例2：合同的成立条件
        data.add(createCorpus(
            "合同成立的条件",
            "合同的成立需要具备以下条件：（一）当事人双方都有缔结合同的意思表示；" +
            "（二）当事人双方对合同的主要条款达成了一致的意思表示；" +
            "（三）当事人的意思表示是真实的；（四）不违反法律和社会公共利益。",
            "民法典",
            "合同法",
            "[\"合同\", \"成立条件\", \"意思表示\"]"
        ));

        // 示例3：合同履行的原则
        data.add(createCorpus(
            "合同履行的原则",
            "当事人应当按照约定全面履行自己的义务。当事人应当遵循诚实信用原则，根据合同的性质、目的和交易习惯履行义务。" +
            "当事人没有约定履行期限、履行期限不明确或者履行期限已经届满的，应当及时履行。",
            "民法典",
            "合同法",
            "[\"合同\", \"履行\", \"诚实信用\"]"
        ));

        // 示例4：买卖合同的一般规定
        data.add(createCorpus(
            "买卖合同的定义及内容",
            "买卖合同是出卖人转移标的物的所有权于买受人，买受人支付价款的合同。" +
            "买卖合同包括商品房买卖合同、机动车买卖合同等。买卖合同应当包括以下主要条款：当事人、标的物、标的物的数量、标的物的质量、价款或者报酬、履行期限地点和方式等。",
            "民法典",
            "买卖合同",
            "[\"买卖合同\", \"定义\", \"商品房\"]"
        ));

        // 示例5：违约责任
        data.add(createCorpus(
            "违约责任概述",
            "当事人一方不履行合同义务或者履行合同义务不符合约定的，应当承担继续履行、采取补救措施或者赔偿损失等违约责任。" +
            "当事人应当按照约定承担违约责任。对违约责任没有约定或者约定不明确，依照本法第五百一十条的规定仍不能确定的，" +
            "违约方应当根据标的物的性质、损失的大小等因素，承担相应的责任。",
            "民法典",
            "合同法",
            "[\"违约\", \"违约责任\", \"损失赔偿\"]"
        ));

        // 示例6：侵权责任法基础
        data.add(createCorpus(
            "侵权责任的基本原则",
            "行为人因过错侵害他人民事权益的，应当承担侵权责任。" +
            "依照法律规定推定行为人有过错，行为人不能证明自己没有过错的，应当承担侵权责任。" +
            "行为人因故意或者重大过失侵害他人民事权益，被侵权人请求相应增加赔偿的，人民法院可以根据侵权人的恶劣情节、获利情况等因素，" +
            "判令其支付的赔偿额为实际损失的一倍以上五倍以下。",
            "民法典",
            "侵权法",
            "[\"侵权\", \"侵权责任\", \"过错\"]"
        ));

        // 示例7：相邻权
        data.add(createCorpus(
            "相邻权的含义及保护",
            "不动产权利人应当按照有利生产、方便生活、团结互助、公平合理的原则，" +
            "正确处理相邻关系。不动产权利人不得违反国家规定和当地习惯，对相邻不动产权利人造成妨碍或者损损。" +
            "相邻权包括：用水权、排水权、通行权、通风采光权等。",
            "民法典",
            "物权法",
            "[\"相邻权\", \"不动产\", \"用水权\"]"
        ));

        // 示例8：知识产权保护
        data.add(createCorpus(
            "著作权的保护",
            "著作权自作品创作完成时产生。未经著作权人许可，不得进行下列行为：（一）复制、发行、展览、表演、放映、广播、编纂其作品；" +
            "（二）将其作品改编、翻译、注释、整理、汇编成新的作品；（三）通过信息网络向公众传播其作品。" +
            "著作权人包括：作者；其他依照法律享有著作权的自然人、法人或者非法人组织。",
            "民法典",
            "知识产权",
            "[\"著作权\", \"知识产权\", \"复制权\"]"
        ));

        // 示例9：建筑工程合同
        data.add(createCorpus(
            "建筑工程合同的特征",
            "建筑工程合同是承包方从事建筑施工活动，发包方支付工程价款的合同。" +
            "建筑工程合同应当采用书面形式。建筑工程合同应当包括以下主要条款：" +
            "工程范围、建设地点、合同价款、工程期限、质量标准、双方的权利义务等。",
            "民法典",
            "建筑工程",
            "[\"建筑工程\", \"合同\", \"工程价款\"]"
        ));

        // 示例10：保险合同基础
        data.add(createCorpus(
            "保险合同的定义及特征",
            "保险合同是保险人与投保人约定，投保人支付保险费，保险人按照约定的可能发生的事故因其发生所造成的财产损失负责赔偿的合同。" +
            "保险合同应当包括以下主要条款：保险人和被保险人的身份或者名称和住所、保险标的、保险事故、保险期间、保险价值、保险金额等。" +
            "保险合同的订立应当遵循平等互利、协商一致、自愿成立的原则。",
            "民法典",
            "保险法",
            "[\"保险合同\", \"保险人\", \"保险费\"]"
        ));

        return data;
    }

    /**
     * 创建语料库记录
     */
    private LegalCorpus createCorpus(String title, String content, String source, String category, String tags) {
        LegalCorpus corpus = new LegalCorpus();
        corpus.setTitle(title);
        corpus.setContent(content);
        corpus.setSource(source);
        corpus.setCategory(category);
        corpus.setTags(tags);
        corpus.setChunkIndex(0); // 表示原始文档，未分块
        corpus.setParentId(null);
        corpus.setDeleted(0);
        corpus.setCreateTime(LocalDateTime.now());
        corpus.setUpdateTime(LocalDateTime.now());
        return corpus;
    }
}
