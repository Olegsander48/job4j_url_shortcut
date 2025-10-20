package ru.job4j.shortcut.service.link;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.shortcut.model.Link;
import ru.job4j.shortcut.model.Site;
import ru.job4j.shortcut.repository.LinkRepository;
import ru.job4j.shortcut.repository.SiteRepository;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SimpleLinkService implements LinkService {
    private final LinkRepository linkRepository;
    private final SiteRepository siteRepository;
    private static final Pattern PATTERN = Pattern.compile("^https?://((?:[a-z0-9-]+\\.)+[a-z]{2,})(?:/|$)");

    public SimpleLinkService(LinkRepository linkRepository, SiteRepository siteRepository) {
        this.linkRepository = linkRepository;
        this.siteRepository = siteRepository;
    }

    @Override
    @Transactional
    public Link save(Link link) {
        String domain = extractDomainName(link.getUrl());
        Optional<Site> siteOptional = siteRepository.findByDomainName(domain);
        if (siteOptional.isEmpty()) {
            String errorMessage = String.format("Site with domain name %s not registered", domain);
            throw new NoSuchElementException(errorMessage);
        }
        link.setSite(siteOptional.get());
        link.setCode(UUID.randomUUID().toString().substring(24));
        return linkRepository.save(link);
    }

    @Override
    @Transactional
    public Optional<Link> findById(int id) {
        return linkRepository.findById(id);
    }

    @Override
    @Transactional
    public Optional<Link> findByCode(String code) {
        linkRepository.incrementTotalByCode(code);
        return linkRepository.findByCode(code);
    }

    @Override
    @Transactional
    public List<Link> findAll() {
        List<Link> links = new ArrayList<>();
        linkRepository.findAll().forEach(links::add);
        return links;
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        linkRepository.deleteById(id);
    }

    private String extractDomainName(String fullUrl) {
        Matcher matcher = PATTERN.matcher(fullUrl);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
