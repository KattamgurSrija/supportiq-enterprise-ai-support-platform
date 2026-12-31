
package supportiq_api.knowledge;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgeBaseService {

    // Store the contents of knowledge documents
    private final List<String> knowledgeDocuments = new ArrayList<>();

    // Load knowledge documents when Spring creates this service
    public KnowledgeBaseService() {
        loadKnowledgeDocuments();
    }

    // Read all text files from resources/knowledge
    private void loadKnowledgeDocuments() {

        try {
            PathMatchingResourcePatternResolver resolver =
                    new PathMatchingResourcePatternResolver();

            Resource[] resources =
                    resolver.getResources("classpath:knowledge/*.txt");

            for (Resource resource : resources) {

                String content = new String(
                        resource.getInputStream().readAllBytes(),
                        StandardCharsets.UTF_8
                );

                knowledgeDocuments.add(content);

                System.out.println(
                        "Knowledge document loaded: "
                                + resource.getFilename()
                );
            }

            System.out.println(
                    "Total knowledge documents loaded: "
                            + knowledgeDocuments.size()
            );

        } catch (IOException e) {

            System.err.println(
                    "Error loading knowledge documents: "
                            + e.getMessage()
            );
        }
    }

    // Return all loaded knowledge documents
    public List<String> getAllKnowledgeDocuments() {
        return new ArrayList<>(knowledgeDocuments);
    }
}
