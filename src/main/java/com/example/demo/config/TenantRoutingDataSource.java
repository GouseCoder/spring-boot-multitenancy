package com.example.demo.config;

import com.example.demo.entity.Tenant;
import com.example.demo.repository.TenantRepository;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TenantRoutingDataSource extends AbstractRoutingDataSource {
    private Map<Object, Object> resolvedDataSources = new ConcurrentHashMap<>();
    private TenantRepository tenantRepository;

    public TenantRoutingDataSource(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Override
    protected Object determineCurrentLookupKey() {
        return TenantContext.getTenantId();
    }

    @Override
    protected DataSource determineTargetDataSource() {
        String tenantId = TenantContext.getTenantId();
        if (!resolvedDataSources.containsKey(tenantId)) {
            Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Unknown tenant: " + tenantId));
            DataSource dataSource = createDataSource(tenant);
            resolvedDataSources.put(tenantId, dataSource);
            setTargetDataSources(resolvedDataSources);
            afterPropertiesSet();
        }
        return (DataSource) resolvedDataSources.get(tenantId);
    }

    private DataSource createDataSource(Tenant tenant) {
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setUrl(tenant.getUrl());
        ds.setUsername(tenant.getUsername());
        ds.setPassword(tenant.getPassword());
        ds.setDriverClassName("org.postgresql.Driver");
        return ds;
    }
}