/**
 * 
 */
package um.haberes.core.service;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.model.BuildEntity;
import org.springframework.stereotype.Service;

import um.haberes.core.exception.BuildException;
import um.haberes.core.repository.JpaBuildRepository;

/**
 * @author daniel
 *
 */
@Service
@Slf4j
public class BuildService {

	private final JpaBuildRepository repository;

	public BuildService(JpaBuildRepository repository) {
		this.repository = repository;
	}

	public BuildEntity findLast() {
		return repository.findTopByOrderByBuildDesc().orElseThrow(() -> new BuildException());
	}

	public BuildEntity add(BuildEntity build) {
		var newBuild = repository.save(build);
        try {
            log.debug("BuildEntity -> " + JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(newBuild));
        } catch (JacksonException e) {
            log.debug("BuildEntity -> null");
        }
        return newBuild;
	}
	
	
}
