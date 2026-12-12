
package com.neerumarga.neerumarga_api.dto;

import java.util.List;

public class MandiPriceRequest {

    private Integer commodityId;
    private Integer stateId;
    private List<Integer> districtId;
    private List<Integer> marketId;
    private String fromDate;
    private String toDate;

    public Integer getCommodityId() {
        return commodityId;
    }

    public void setCommodityId(Integer commodityId) {
        this.commodityId = commodityId;
    }

    public Integer getStateId() {
        return stateId;
    }

    public void setStateId(Integer stateId) {
        this.stateId = stateId;
    }

    public List<Integer> getDistrictId() {
        return districtId;
    }

    public void setDistrictId(List<Integer> districtId) {
        this.districtId = districtId;
    }

    public List<Integer> getMarketId() {
        return marketId;
    }

    public void setMarketId(List<Integer> marketId) {
        this.marketId = marketId;
    }

    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }
}
