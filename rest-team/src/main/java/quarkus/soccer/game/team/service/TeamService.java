package quarkus.soccer.game.team.service;

import quarkus.soccer.game.team.dataaccessobject.CountryRepository;
import quarkus.soccer.game.team.dataaccessobject.TeamRepository;
import quarkus.soccer.game.team.domainobject.CountryDO;
import quarkus.soccer.game.team.domainobject.TeamDO;
import quarkus.soccer.game.team.exception.EntityAlreadyExistsException;
import quarkus.soccer.game.team.exception.EntityNotFoundException;
import quarkus.soccer.game.team.util.Range;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional(Transactional.TxType.SUPPORTS)
public class TeamService {

    private TeamRepository teamRepository;
    private CountryRepository countryRepository;

    @Inject
    public TeamService(TeamRepository teamRepository, CountryRepository countryRepository) {
        this.teamRepository = teamRepository;
        this.countryRepository = countryRepository;
    }

    public TeamDO findRandom() throws EntityNotFoundException {
        return teamRepository.findRandomAndDeletedIsFalse().orElseThrow(() -> new EntityNotFoundException("Could not find any team"));
    }

    public List<TeamDO> findByName(String name) {
        return teamRepository.findByNameAndDeletedIsFalse(name);
    }

    public List<TeamDO> findByCountryCode(String countryCode, int pageIndex, int pageSize) {
        return teamRepository.findByCountryCodeAndDeletedIsFalse(countryCode, pageIndex, pageSize);
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public TeamDO create(@Valid TeamDO team) throws EntityAlreadyExistsException {
        String countryCode = team.getCountryDO().getCode();
        if (teamRepository.existsByNameAndCountryCode(team.getName(), countryCode)) {
            throw alreadyExists(team.getName(), countryCode);
        }

        Optional<CountryDO> countryDO = countryRepository.findByCountryCode(countryCode);
        countryDO.ifPresent(team::setCountryDO);
        teamRepository.persist(team);

        return team;
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public TeamDO update(Long teamId, @Valid TeamDO team) throws EntityNotFoundException, EntityAlreadyExistsException {
        TeamDO teamSaved = findTeamChecked(teamId);
        String countryCode = team.getCountryDO().getCode();
        if (teamRepository.existsByNameAndCountryCodeAndIdNot(team.getName(), countryCode, teamId)) {
            throw alreadyExists(team.getName(), countryCode);
        }

        Optional<CountryDO> countrySaved = countryRepository.findByCountryCode(countryCode);

        updateTeam(team, teamSaved, countrySaved.orElse(team.getCountryDO()));

        return teamSaved;
    }

    private EntityAlreadyExistsException alreadyExists(String name, String countryCode) {
        return new EntityAlreadyExistsException("Team with name '" + name + "' already exists for country: " + countryCode);
    }

    private void updateTeam(TeamDO team, TeamDO teamSaved, CountryDO countryDO) {
        team.getNickName().ifPresent(teamSaved::setNickName);
        teamSaved.setLevel(generateNewLevel(team.getLevel(), teamSaved.getLevel()));
        teamSaved.setName(team.getName());
        teamSaved.setFounded(team.getFounded());
        teamSaved.setPicture(team.getPicture());

        teamSaved.setCountryDO(countryDO);
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public TeamDO updateLevel(Long teamId, @Range(min = 1.0, max = 10.0) Double level) throws EntityNotFoundException {
        TeamDO teamSaved = findTeamChecked(teamId);
        teamSaved.setLevel(generateNewLevel(level, teamSaved.getLevel()));

        return teamSaved;
    }

    private Double generateNewLevel(Double newLevel, Double oldLevel) {
        return Double.sum(newLevel, oldLevel) / 2;
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public void delete(Long teamId) throws EntityNotFoundException {
        TeamDO teamDO = findTeamChecked(teamId);
        teamDO.setDeleted(true);
    }


    private TeamDO findTeamChecked(Long teamId) throws EntityNotFoundException {
        return teamRepository.findByIdAndDeletedIsFalse(teamId).orElseThrow(() -> new EntityNotFoundException("Could not find team with id: " + teamId));
    }


}
