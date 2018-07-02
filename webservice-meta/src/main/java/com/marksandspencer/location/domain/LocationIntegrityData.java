package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Document(collection = "location-admin")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class LocationIntegrityData {


	@JsonProperty
	@Id
	private String id;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private LocalDate fromDate;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private LocalDate toDate;

	@JsonProperty
	private List<String> additionalLocationIdsInCSV;

	@JsonProperty
	private List<String> additionalLocationIdsInDB;

	@JsonProperty
	private String status;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private LocalDate lastUpdated;

	public String getId() {
		return id;
	}

	public void setId(final String id) {
		this.id = id;
	}


	public String getStatus() {
		return status;
	}

	public LocationIntegrityData(final LocalDate fromDate, final LocalDate toDate, final List<String> additionalLocationIdsInCSV, final List<String> additionalLocationIdsInDB, final String status) {
		this.id = String.valueOf(System.currentTimeMillis());
		this.fromDate = fromDate;
		this.toDate = toDate;
		this.additionalLocationIdsInCSV = additionalLocationIdsInCSV;
		this.additionalLocationIdsInDB = additionalLocationIdsInDB;
		this.status = status;
		this.lastUpdated = LocalDate.now();
	}

	public LocalDate getFromDate() {
		return fromDate;
	}

	public void setFromDate(LocalDate fromDate) {
		this.fromDate = fromDate;
	}

	public LocalDate getToDate() {
		return toDate;
	}

	public void setToDate(LocalDate toDate) {
		this.toDate = toDate;
	}

	public List<String> getAdditionalLocationIdsInCSV() {
		return additionalLocationIdsInCSV;
	}

	public void setAdditionalLocationIdsInCSV(List<String> additionalLocationIdsInCSV) {
		this.additionalLocationIdsInCSV = additionalLocationIdsInCSV;
	}

	public List<String> getAdditionalLocationIdsInDB() {
		return additionalLocationIdsInDB;
	}

	public void setAdditionalLocationIdsInDB(List<String> additionalLocationIdsInDB) {
		this.additionalLocationIdsInDB = additionalLocationIdsInDB;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDate getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(LocalDate lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("id", id)
				.append("fromDate", fromDate)
				.append("toDate", toDate)
				.append("additionalLocationIdsInCSV", additionalLocationIdsInCSV)
				.append("additionalLocationIdsInDB", additionalLocationIdsInDB)
				.append("status", status)
				.append("lastUpdated", lastUpdated)
				.toString();
	}
}
